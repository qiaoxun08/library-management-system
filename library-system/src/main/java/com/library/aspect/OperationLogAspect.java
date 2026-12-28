package com.library.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.annotation.OperLog;
import com.library.entity.OperationLog;
import com.library.dto.Result;
import com.library.service.OperationLogService;
import com.library.util.JwtUtil;
import com.library.config.RequestIdFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Aspect
@Component
public class OperationLogAspect {

    private static final Logger log = LoggerFactory.getLogger(OperationLogAspect.class);

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    @Pointcut("@annotation(com.library.annotation.OperLog)")
    public void logPointcut() {
    }

    @Around("logPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        Throwable failure = null;
        Object returnValue = null;
        try {
            returnValue = joinPoint.proceed();
            return returnValue;
        } catch (Throwable e) {
            failure = e;
            throw e;
        } finally {
            long costTime = System.currentTimeMillis() - startTime;
            try {
                recordLog(joinPoint, costTime, failure, returnValue);
            } catch (Exception e) {
                log.error("记录操作日志失败", e);
            }
        }
    }

    private void recordLog(ProceedingJoinPoint joinPoint, long costTime, Throwable failure, Object returnValue) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        OperLog operLog = method.getAnnotation(OperLog.class);

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return;
        }
        HttpServletRequest request = attributes.getRequest();

        String username = "未知";
        String role = "未知";
        Integer userId = null;
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                username = jwtUtil.getUsernameFromToken(token);
                role = jwtUtil.getRoleFromToken(token);
                Object tokenUserId = jwtUtil.getAllClaimsFromToken(token).get("userId");
                if (tokenUserId instanceof Integer id) {
                    userId = id;
                }
            } catch (Exception e) {
                log.warn("解析JWT token失败", e);
            }
        }

        // 构建详细的操作信息
        String detail = buildDetail(joinPoint, signature, costTime);

        OperationLog logEntity = new OperationLog();
        logEntity.setUserId(userId);
        logEntity.setUsername(username);
        logEntity.setRole(role);
        logEntity.setModule(operLog.module());
        logEntity.setAction(operLog.action());
        logEntity.setDetail(detail);
        logEntity.setIp(getClientIp(request));
        logEntity.setRequestId(resolveRequestId(request));
        boolean failed = failure != null
                || (returnValue instanceof Result<?> envelope && envelope.getCode() != null && envelope.getCode() >= 400);
        logEntity.setResult(failed ? "FAILURE" : "SUCCESS");
        logEntity.setTargetType(joinPoint.getSignature().getDeclaringType().getSimpleName());
        logEntity.setTargetId(resolveTargetId(signature, joinPoint.getArgs()));
        if (failed) {
            String message;
            if (failure != null) {
                message = failure.getMessage() == null ? failure.getClass().getSimpleName() : failure.getMessage();
            } else {
                message = ((Result<?>) returnValue).getMessage();
            }
            if (message == null || message.isBlank()) {
                message = "Request failed";
            }
            logEntity.setErrorMessage(message.length() > 500 ? message.substring(0, 500) : message);
        }

        operationLogService.saveLog(logEntity);
    }

    private String resolveRequestId(HttpServletRequest request) {
        String mdcRequestId = MDC.get(RequestIdFilter.REQUEST_ID_MDC_KEY);
        if (mdcRequestId != null && !mdcRequestId.isBlank()) {
            return mdcRequestId;
        }
        String requestId = request.getHeader("X-Request-ID");
        return requestId == null || requestId.isBlank() ? UUID.randomUUID().toString() : requestId;
    }

    private String resolveTargetId(MethodSignature signature, Object[] args) {
        String[] names = signature.getParameterNames();
        if (names == null || args == null) {
            return null;
        }
        for (int i = 0; i < names.length && i < args.length; i++) {
            String name = names[i].toLowerCase();
            if (args[i] != null && (name.equals("id") || name.endsWith("id"))) {
                return String.valueOf(args[i]);
            }
        }
        return null;
    }

    private String buildDetail(ProceedingJoinPoint joinPoint, MethodSignature signature, long costTime) {
        StringBuilder sb = new StringBuilder();
        sb.append("耗时: ").append(costTime).append("ms");

        // 记录方法参数
        Object[] args = joinPoint.getArgs();
        String[] paramNames = signature.getParameterNames();
        if (args != null && args.length > 0) {
            sb.append("; 参数: ");
            for (int i = 0; i < args.length; i++) {
                if (args[i] == null) continue;
                // 跳过 request/response 等大对象
                String className = args[i].getClass().getSimpleName();
                if (className.contains("Request") || className.contains("Response")
                        || className.contains("Session") || className.contains("InputStream")) {
                    continue;
                }
                if (i > 0) sb.append(", ");
                sb.append(paramNames[i]).append("=");
                // 敏感字段脱敏：不依赖类名约定，按参数名判断（password/secret/token/key）
                String pname = paramNames[i].toLowerCase();
                if (pname.contains("password") || pname.contains("secret")
                        || pname.contains("token") || pname.contains("captcha")) {
                    sb.append("******");
                    continue;
                }
                try {
                    String json = objectMapper.writeValueAsString(args[i]);
                    // 截断过长的内容
                    if (json.length() > 200) {
                        json = json.substring(0, 200) + "...";
                    }
                    sb.append(json);
                } catch (Exception e) {
                    sb.append(args[i].toString());
                }
            }
        }

        return sb.toString();
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.substring(0, ip.indexOf(",")).trim();
        }
        return ip;
    }
}
