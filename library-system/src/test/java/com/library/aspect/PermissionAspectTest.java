package com.library.aspect;

import com.library.annotation.RequirePermission;
import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("PermissionAspect 单元测试")
class PermissionAspectTest {

    @Mock
    private ProceedingJoinPoint joinPoint;

    private final PermissionAspect aspect = new PermissionAspect();

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("任一声明权限满足时允许访问")
    void allowsWhenAnyPermissionMatches() throws Throwable {
        RequirePermission annotation = annotation();
        authenticate("book:update");
        when(joinPoint.proceed()).thenReturn("ok");

        Object result = aspect.checkPermission(joinPoint, annotation);

        assertEquals("ok", result);
    }

    @Test
    @DisplayName("缺少动作权限时拒绝访问")
    void rejectsWhenPermissionMissing() throws Throwable {
        RequirePermission annotation = annotation();
        authenticate("book:view");

        assertThrows(AccessDeniedException.class, () -> aspect.checkPermission(joinPoint, annotation));
    }

    private RequirePermission annotation() throws NoSuchMethodException {
        Method method = getClass().getDeclaredMethod("protectedAction");
        return method.getAnnotation(RequirePermission.class);
    }

    private void authenticate(String permission) {
        var authentication = new UsernamePasswordAuthenticationToken(
                "tester",
                null,
                List.of(new SimpleGrantedAuthority(permission))
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @RequirePermission(value = "book:create,book:update", allRequired = false)
    private void protectedAction() {
    }
}
