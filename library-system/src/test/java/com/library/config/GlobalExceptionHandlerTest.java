package com.library.config;

import com.library.exception.BusinessException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("GlobalExceptionHandler 单元测试")
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    @DisplayName("业务错误码映射为对应 HTTP 状态")
    void mapsBusinessCodeToHttpStatus() {
        ResponseEntity<?> conflict = handler.handleBusinessException(new BusinessException(409, "state changed"));
        ResponseEntity<?> forbidden = handler.handleBusinessException(new BusinessException(403, "denied"));

        assertEquals(HttpStatus.CONFLICT, conflict.getStatusCode());
        assertEquals(HttpStatus.FORBIDDEN, forbidden.getStatusCode());
    }

    @Test
    @DisplayName("未知业务错误码回退为 400")
    void fallsBackToBadRequestForUnknownCode() {
        ResponseEntity<?> response = handler.handleBusinessException(new BusinessException(5919, "unknown"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
