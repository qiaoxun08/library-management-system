package com.library.event;

import com.library.entity.LoginLog;
import com.library.mapper.LoginLogMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class LoginLogEventHandler {

    private static final Logger log = LoggerFactory.getLogger(LoginLogEventHandler.class);

    @Autowired
    private LoginLogMapper loginLogMapper;

    @Async("logExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void record(LoginLogEvent event) {
        try {
            LoginLog loginLog = new LoginLog();
            loginLog.setUsername(event.username());
            loginLog.setRole(event.role());
            loginLog.setLoginTime(java.time.LocalDateTime.now());
            loginLog.setIp(event.ip());
            loginLog.setUserAgent(event.userAgent());
            loginLog.setStatus(event.status());
            loginLog.setFailReason(event.failReason());
            loginLogMapper.insert(loginLog);
        } catch (Exception e) {
            log.error("异步写入登录日志失败: username={}, role={}", event.username(), event.role(), e);
        }
    }
}
