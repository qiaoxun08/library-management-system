package com.library.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("RedisLockService 本地降级测试")
class RedisLockServiceLocalTest {

    private RedisLockService service;

    @BeforeEach
    void setUp() {
        service = new RedisLockService();
        ReflectionTestUtils.setField(service, "redisTemplate", null);
        ReflectionTestUtils.setField(service, "localLockFallback", true);
    }

    @Test
    @DisplayName("过期本地锁可以被重新获取")
    void expiredLocalLockCanBeReacquired() {
        assertNotNull(service.tryLock("local:expired", 0));

        assertNotNull(service.tryLock("local:expired", 1));
    }

    @Test
    @DisplayName("非持有者不能释放本地锁")
    void onlyOwnerCanReleaseLocalLock() {
        String owner = service.tryLock("local:owner", 1);
        assertNotNull(owner);

        assertFalse(service.unlock("local:owner", "wrong"));
        assertTrue(service.unlock("local:owner", owner));
    }
}
