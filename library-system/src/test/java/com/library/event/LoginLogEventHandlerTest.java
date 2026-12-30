package com.library.event;

import com.library.entity.LoginLog;
import com.library.mapper.LoginLogMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("LoginLogEventHandler 单元测试")
class LoginLogEventHandlerTest {

    @Mock
    private LoginLogMapper loginLogMapper;

    @InjectMocks
    private LoginLogEventHandler handler;

    @Test
    @DisplayName("record 写入登录日志记录")
    void recordInsertsLoginLog() {
        LoginLogEvent event = new LoginLogEvent("20260001", "reader", 1, null, "127.0.0.1", "JUnit");
        handler.record(event);

        ArgumentCaptor<LoginLog> captor = ArgumentCaptor.forClass(LoginLog.class);
        verify(loginLogMapper).insert(captor.capture());
        LoginLog saved = captor.getValue();
        assertEquals("20260001", saved.getUsername());
        assertEquals("reader", saved.getRole());
        assertEquals(1, saved.getStatus());
        assertNull(saved.getFailReason());
        assertEquals("127.0.0.1", saved.getIp());
        assertEquals("JUnit", saved.getUserAgent());
        assertNotNull(saved.getLoginTime());
    }

    @Test
    @DisplayName("监听器允许在无事务上下文时执行")
    void listenerUsesFallbackExecution() throws NoSuchMethodException {
        Method method = LoginLogEventHandler.class.getMethod("record", LoginLogEvent.class);
        TransactionalEventListener annotation = method.getAnnotation(TransactionalEventListener.class);
        assertNotNull(annotation);
        assertEquals(TransactionPhase.AFTER_COMMIT, annotation.phase());
        assertTrue(annotation.fallbackExecution());
    }
}
