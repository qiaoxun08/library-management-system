package com.library.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.core.io.support.ResourcePropertySource;
import org.springframework.mock.env.MockEnvironment;

import java.io.IOException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RedisConfigurationTest {
    @Test
    void composeVariablesReachSpringBootRedisProperties() throws IOException {
        String password = UUID.randomUUID().toString();
        MockEnvironment environment = new MockEnvironment()
                .withProperty("SPRING_REDIS_HOST", "redis")
                .withProperty("SPRING_REDIS_PORT", "6381")
                .withProperty("SPRING_REDIS_PASSWORD", password);
        environment.getPropertySources().addLast(new ResourcePropertySource("classpath:application.properties"));

        RedisProperties redis = Binder.get(environment).bindOrCreate("spring.data.redis", RedisProperties.class);
        assertEquals("redis", redis.getHost());
        assertEquals(6381, redis.getPort());
        assertEquals(password, redis.getPassword());
    }
}
