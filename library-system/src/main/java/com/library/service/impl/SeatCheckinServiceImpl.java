package com.library.service.impl;

import com.library.dto.ReservationDTO;
import com.library.entity.SeatCheckin;
import com.library.exception.BusinessException;
import com.library.mapper.SeatCheckinMapper;
import com.library.mapper.SeatMapper;
import com.library.mapper.ReservationMapper;
import com.library.entity.Seat;
import com.library.service.SeatCheckinService;
import com.library.service.BlacklistService;
import com.library.service.SystemConfigService;
import com.library.service.RedisLockService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Supplier;

/**
 * 座位签到服务实现
 */
@Service
public class SeatCheckinServiceImpl implements SeatCheckinService {

    private static final Logger log = LoggerFactory.getLogger(SeatCheckinServiceImpl.class);
    private static final DateTimeFormatter SLOT_TIME_FORMATTER = DateTimeFormatter.ofPattern("H:mm");

    @Autowired
    private SeatCheckinMapper seatCheckinMapper;

    @Autowired
    private SeatMapper seatMapper;

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private BlacklistService blacklistService;

    @Autowired
    private SystemConfigService systemConfigService;

    @Autowired
    private RedisLockService redisLockService;

    @Autowired(required = false)
    private PlatformTransactionManager transactionManager;

    @Override
    public List<SeatCheckin> getAllCheckins() {
        return seatCheckinMapper.findAll();
    }

    @Override
    public SeatCheckin getCheckinById(Integer id) {
        SeatCheckin checkin = seatCheckinMapper.findById(id);
        if (checkin == null) {
            throw new BusinessException("签到记录不存在");
        }
        return checkin;
    }

    @Override
    public List<SeatCheckin> getCheckinsByReaderId(Integer readerId) {
        return seatCheckinMapper.findByReaderId(readerId);
    }

    @Override
    public SeatCheckin checkin(Integer seatId, Integer readerId, Integer reservationId) {
        // 使用分布式锁防止并发签到同一座位，并在锁内完成事务提交
        String lockKey = "seat:checkin:" + seatId;
        return redisLockService.executeWithLock(lockKey, 5, () -> inTransaction(() -> {
            if (reservationId == null) {
                throw new BusinessException("必须提供已批准的座位预约ID");
            }
            ReservationDTO reservation = reservationMapper.findById(reservationId);
            if (reservation == null || !Integer.valueOf(1).equals(reservation.getStatus())) {
                throw new BusinessException("预约不存在或未批准");
            }
            if (!Integer.valueOf(readerId).equals(reservation.getReaderId())
                    || !Integer.valueOf(seatId).equals(reservation.getSeatId())) {
                throw new BusinessException("预约与读者或座位不匹配");
            }
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime start = reservation.getStartTime();
            LocalDateTime end = reservation.getEndTime();
            String slot = reservation.getPreferredTimeSlot();
            if (slot != null && slot.matches("\\d{1,2}:\\d{2}-\\d{1,2}:\\d{2}") && reservation.getReservationDate() != null) {
                String[] parts = slot.split("-");
                start = reservation.getReservationDate().toLocalDate().atTime(LocalTime.parse(parts[0], SLOT_TIME_FORMATTER));
                end = reservation.getReservationDate().toLocalDate().atTime(LocalTime.parse(parts[1], SLOT_TIME_FORMATTER));
            }
            if (start == null || end == null || now.isBefore(start.minusMinutes(15)) || now.isAfter(end.plusMinutes(15))) {
                throw new BusinessException("当前不在预约签到时间窗内");
            }

            // 检查座位是否存在
            Seat seat = seatMapper.findById(seatId);
            if (seat == null) {
                throw new BusinessException("座位不存在");
            }

            // 检查读者是否已有在用座位
            SeatCheckin activeCheckin = seatCheckinMapper.findActiveByReaderId(readerId);
            if (activeCheckin != null) {
                throw new BusinessException("您已有在用座位，请先签退");
            }

            // 检查座位是否已被占用
            SeatCheckin activeSeat = seatCheckinMapper.findActiveBySeatId(seatId);
            if (activeSeat != null) {
                throw new BusinessException("该座位已被占用");
            }

            // 创建签到记录
            SeatCheckin checkin = new SeatCheckin();
            checkin.setSeatId(seatId);
            checkin.setReaderId(readerId);
            checkin.setReservationId(reservationId);
            checkin.setStatus(1); // 1: 使用中
            seatCheckinMapper.insert(checkin);

            // 更新座位状态为使用中
            seat.setStatus(1);
            seatMapper.update(seat);

            return checkin;
        }));
    }

    private <T> T inTransaction(Supplier<T> action) {
        if (transactionManager == null) return action.get();
        return new TransactionTemplate(transactionManager).execute(status -> action.get());
    }

    @Override
    @Transactional
    public SeatCheckin checkout(Integer checkinId) {
        SeatCheckin checkin = seatCheckinMapper.findById(checkinId);
        if (checkin == null) {
            throw new BusinessException("签到记录不存在");
        }

        if (checkin.getStatus() != 1) {
            throw new BusinessException("该签到记录不是使用中状态");
        }

        int updated = seatCheckinMapper.checkout(checkinId);
        if (updated == 0) {
            throw new BusinessException(409, "签到状态已变化，请刷新后重试");
        }

        checkin.setCheckoutTime(LocalDateTime.now());
        checkin.setStatus(0); // 0: 已签退

        // 更新座位状态为空闲
        Seat seat = seatMapper.findById(checkin.getSeatId());
        if (seat != null) {
            seat.setStatus(0);
            seatMapper.update(seat);
        }

        return checkin;
    }

    /**
     * 定时任务：每5分钟释放已批准但超过30分钟未签到的座位预约
     */
    @Scheduled(fixedRate = 300000)
    @Transactional
    public void releaseUncheckinedReservations() {
        log.info("开始检查未签到的座位预约...");
        String minutesStr = systemConfigService.getConfigValue("library.seat.auto-release-minutes");
        int minutes = minutesStr != null ? Integer.parseInt(minutesStr) : 30;

        // 查询已批准(status=1)且有座位(seat_id不为空)且创建时间超过指定分钟的预约
        List<ReservationDTO> approvedReservations = reservationMapper.findByStatus(1);
        LocalDateTime cutoffTime = LocalDateTime.now().minusMinutes(minutes);

        for (ReservationDTO reservation : approvedReservations) {
            if (reservation.getSeatId() != null && reservation.getStartTime() != null) {
                // 计算预约的实际开始时间：
                // reservation_date 是预约创建日期，提前一天预约的不能一过午夜就被释放；
                // 有 preferredTimeSlot（如 "09:00-10:00"）时，开始时间 = 预约日期 + 时段起点
                LocalDateTime intendedStart = reservation.getStartTime();
                String slot = reservation.getPreferredTimeSlot();
                if (slot != null && slot.matches("\\d{1,2}:\\d{2}-\\d{1,2}:\\d{2}")) {
                    try {
                        java.time.LocalTime slotStart = java.time.LocalTime.parse(slot.split("-")[0]);
                        intendedStart = reservation.getStartTime().toLocalDate().atTime(slotStart);
                    } catch (Exception e) {
                        log.warn("解析预约时段失败: reservationId={}, slot={}", reservation.getId(), slot);
                    }
                }
                if (intendedStart.isBefore(cutoffTime)) {
                    // 检查是否已有签到记录
                    SeatCheckin activeCheckin = seatCheckinMapper.findActiveBySeatId(reservation.getSeatId());
                    if (activeCheckin == null) {
                        // 超时未签到，释放座位
                        int updated = reservationMapper.transitionStatus(reservation.getId(), 4, 1); // approved -> expired
                        if (updated == 0) {
                            log.debug("预约状态已变化，跳过超时释放: reservationId={}", reservation.getId());
                            continue;
                        }
                        Seat seat = seatMapper.findById(reservation.getSeatId());
                        if (seat != null) {
                            seat.setStatus(0);
                            seatMapper.update(seat);
                        }
                        // 违约累计
                        blacklistService.incrementViolation(reservation.getReaderId());
                        log.info("释放超时未签到座位: reservationId={}, seatId={}, readerId={}",
                                reservation.getId(), reservation.getSeatId(), reservation.getReaderId());
                    }
                }
            }
        }
        log.info("未签到座位检查完成");
    }
}
