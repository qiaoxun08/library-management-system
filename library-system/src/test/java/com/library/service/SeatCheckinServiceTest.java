package com.library.service;

import com.library.dto.ReservationDTO;
import com.library.entity.Seat;
import com.library.entity.SeatCheckin;
import com.library.exception.BusinessException;
import com.library.mapper.ReservationMapper;
import com.library.mapper.SeatCheckinMapper;
import com.library.mapper.SeatMapper;
import com.library.service.impl.SeatCheckinServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SeatCheckinService 单元测试")
class SeatCheckinServiceTest {

    @Mock
    private SeatCheckinMapper seatCheckinMapper;

    @Mock
    private SeatMapper seatMapper;

    @Mock
    private ReservationMapper reservationMapper;

    @Mock
    private RedisLockService redisLockService;

    @InjectMocks
    private SeatCheckinServiceImpl seatCheckinService;

    @BeforeEach
    void setUp() {
        doAnswer(invocation -> {
            RedisLockService.LockAction<?> action = invocation.getArgument(2);
            return action.execute();
        }).when(redisLockService).executeWithLock(anyString(), anyLong(), any(RedisLockService.LockAction.class));
    }

    @Test
    @DisplayName("支持单位数小时时段并成功签到")
    void checkinParsesSingleDigitHourSlot() {
        LocalDateTime now = LocalDateTime.now();
        String slot = now.getHour() < 8 ? "0:00-9:00" : "8:00-23:59";

        ReservationDTO reservation = new ReservationDTO();
        reservation.setId(10);
        reservation.setStatus(1);
        reservation.setReaderId(7);
        reservation.setSeatId(3);
        reservation.setReservationDate(now);
        reservation.setPreferredTimeSlot(slot);

        Seat seat = new Seat();
        seat.setId(3);
        seat.setStatus(0);

        when(reservationMapper.findById(10)).thenReturn(reservation);
        when(seatMapper.findById(3)).thenReturn(seat);
        when(seatCheckinMapper.findActiveByReaderId(7)).thenReturn(null);
        when(seatCheckinMapper.findActiveBySeatId(3)).thenReturn(null);

        SeatCheckin result = seatCheckinService.checkin(3, 7, 10);

        assertEquals(3, result.getSeatId());
        assertEquals(7, result.getReaderId());
        assertEquals(10, result.getReservationId());
        assertEquals(1, result.getStatus());
        assertEquals(1, seat.getStatus());
        verify(seatCheckinMapper).insert(any(SeatCheckin.class));
        verify(seatMapper).update(seat);
    }

    @Test
    @DisplayName("拒绝空预约ID")
    void checkinRejectsNullReservationId() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> seatCheckinService.checkin(3, 7, null));
        assertTrue(ex.getMessage().contains("预约ID"));
    }

    @Test
    @DisplayName("拒绝未批准预约")
    void checkinRejectsUnapprovedReservation() {
        ReservationDTO reservation = new ReservationDTO();
        reservation.setId(10);
        reservation.setStatus(0);
        reservation.setReaderId(7);
        reservation.setSeatId(3);
        when(reservationMapper.findById(10)).thenReturn(reservation);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> seatCheckinService.checkin(3, 7, 10));
        assertTrue(ex.getMessage().contains("未批准"));
    }

    @Test
    @DisplayName("拒绝读者或座位不匹配的预约")
    void checkinRejectsMismatchedReaderOrSeat() {
        ReservationDTO reservation = new ReservationDTO();
        reservation.setId(10);
        reservation.setStatus(1);
        reservation.setReaderId(99);
        reservation.setSeatId(3);
        when(reservationMapper.findById(10)).thenReturn(reservation);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> seatCheckinService.checkin(3, 7, 10));
        assertTrue(ex.getMessage().contains("不匹配"));
    }

    @Test
    @DisplayName("拒绝超出预约时间窗的签到")
    void checkinRejectsOutOfWindowSlot() {
        ReservationDTO reservation = new ReservationDTO();
        reservation.setId(10);
        reservation.setStatus(1);
        reservation.setReaderId(7);
        reservation.setSeatId(3);
        reservation.setReservationDate(LocalDateTime.now().minusDays(2));
        reservation.setPreferredTimeSlot("8:00-12:00");
        when(reservationMapper.findById(10)).thenReturn(reservation);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> seatCheckinService.checkin(3, 7, 10));
        assertTrue(ex.getMessage().contains("时间窗"));
    }
}
