package com.library.aspect;

import com.library.dto.Result;
import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ResultStatusAspect 单元测试")
class ResultStatusAspectTest {

    @Mock
    private ProceedingJoinPoint joinPoint;

    private final ResultStatusAspect aspect = new ResultStatusAspect();

    @AfterEach
    void clearContext() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    @DisplayName("控制器错误包体映射为 HTTP 错误状态")
    void mapsErrorEnvelopeToHttpStatus() throws Throwable {
        MockHttpServletResponse response = new MockHttpServletResponse();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest(), response));
        when(joinPoint.proceed()).thenReturn(Result.error(409, "conflict"));

        aspect.applyStatus(joinPoint);

        assertEquals(409, response.getStatus());
    }
}
