package com.library.config;

import com.library.dto.Result;
import com.library.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Locale;

/**
 * 全局异常处理器
 * 区分业务异常(400)、权限异常(403)和系统异常(500)
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @Autowired
    private MessageSource messageSource;

    /**
     * 处理自定义业务异常 -> 400
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Void>> handleBusinessException(BusinessException e) {
        HttpStatus status = resolveStatus(e.getCode());
        return ResponseEntity.status(status).body(Result.error(e.getCode(), e.getMessage()));
    }

    /**
     * 处理未分类的 RuntimeException -> 500
     * 不向客户端返回原始异常消息，避免泄露数据库错误、NPE 细节等内部信息
     */
    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleRuntimeException(RuntimeException e, Locale locale) {
        log.error("未捕获的运行时异常: ", e);
        String message = messageSource.getMessage("error.server.internal", null, locale);
        return Result.error(500, message);
    }

    /**
     * 处理权限异常 -> 403
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Result<Void> handleAccessDeniedException(AccessDeniedException e, Locale locale) {
        String message = messageSource.getMessage("error.access.denied", null, locale);
        return Result.error(403, message);
    }

    /**
     * 处理参数校验异常 -> 400
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleValidationException(MethodArgumentNotValidException e, Locale locale) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse(messageSource.getMessage("error.validation.failed", null, locale));
        return Result.error(400, message);
    }

    /**
     * 处理请求体解析异常 -> 400
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleHttpMessageNotReadableException(HttpMessageNotReadableException e, Locale locale) {
        String message = messageSource.getMessage("error.request.body.invalid", null, locale);
        return Result.error(400, message);
    }

    /**
     * 处理其他未捕获的系统异常 -> 500（不暴露内部信息）
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleException(Exception e, Locale locale) {
        log.error("系统异常: ", e);
        String message = messageSource.getMessage("error.server.internal", null, locale);
        return Result.error(500, message);
    }

    private HttpStatus resolveStatus(int code) {
        HttpStatus status = HttpStatus.resolve(code);
        return status != null ? status : HttpStatus.BAD_REQUEST;
    }
}
