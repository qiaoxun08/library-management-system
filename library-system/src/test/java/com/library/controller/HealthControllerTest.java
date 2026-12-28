package com.library.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("HealthController 单元测试")
class HealthControllerTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private StringRedisTemplate redisTemplate;

    @InjectMocks
    private HealthController healthController;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(healthController, "appVersion", "test-version");
    }

    @Test
    @DisplayName("数据库和 Redis 可用时返回 Ready")
    void readinessReturnsUp() {
        when(jdbcTemplate.queryForObject(eq("SELECT 1"), eq(Integer.class))).thenReturn(1);
        when(redisTemplate.execute(any(RedisCallback.class))).thenReturn("PONG");

        ResponseEntity<Map<String, Object>> response = healthController.readiness();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("UP", response.getBody().get("status"));
    }

    @Test
    @DisplayName("Redis 不可用时返回 Service Unavailable")
    void readinessReturnsDownWhenRedisFails() {
        when(jdbcTemplate.queryForObject(eq("SELECT 1"), eq(Integer.class))).thenReturn(1);
        when(redisTemplate.execute(any(RedisCallback.class))).thenThrow(new IllegalStateException("redis unavailable"));

        ResponseEntity<Map<String, Object>> response = healthController.readiness();

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertEquals("DOWN", response.getBody().get("status"));
    }
}
