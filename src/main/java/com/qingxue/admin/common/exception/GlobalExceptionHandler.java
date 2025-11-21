package com.qingxue.admin.common.exception;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import lombok.extern.slf4j.Slf4j;

/**
 * 全局异常处理器 统一处理系统中的各类异常，记录完整堆栈信息，并对返回信息进行脱敏处理
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理认证异常
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleBadCredentialsException(BadCredentialsException e) {
        log.error("认证失败: {}", e.getMessage(), e);
        Map<String, Object> response = buildResponse(HttpStatus.UNAUTHORIZED.value(), "用户名或密码错误", null);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * 处理参数校验异常（@RequestBody 参数校验）
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        String errorMessage = e.getBindingResult().getFieldErrors().stream().map(FieldError::getDefaultMessage)
            .collect(Collectors.joining("; "));
        log.error("参数校验失败: {}", errorMessage, e);
        Map<String, Object> response = buildResponse(HttpStatus.BAD_REQUEST.value(), "参数校验失败: " + errorMessage, null);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * 处理参数绑定异常（@ModelAttribute 参数校验）
     */
    @ExceptionHandler(BindException.class)
    public ResponseEntity<Map<String, Object>> handleBindException(BindException e) {
        String errorMessage = e.getBindingResult().getFieldErrors().stream().map(FieldError::getDefaultMessage)
            .collect(Collectors.joining("; "));
        log.error("参数绑定失败: {}", errorMessage, e);
        Map<String, Object> response = buildResponse(HttpStatus.BAD_REQUEST.value(), "参数绑定失败: " + errorMessage, null);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * 处理SQL约束违反异常
     */
    @ExceptionHandler(SQLIntegrityConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>>
        handleSQLIntegrityConstraintViolationException(SQLIntegrityConstraintViolationException e) {
        log.error("数据库约束违反异常: {}", e.getMessage(), e);
        Map<String, Object> response = buildResponse(HttpStatus.CONFLICT.value(), "数据冲突：该记录已存在或违反唯一性约束", null);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * 处理业务异常
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException e) {
        log.error("业务异常: {}", e.getMessage(), e);
        // 返回业务异常的原始消息，但记录完整堆栈
        Map<String, Object> response =
            buildResponse(HttpStatus.BAD_REQUEST.value(), e.getMessage() != null ? e.getMessage() : "操作失败", null);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * 处理未知异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleException(Exception e) {
        log.error("系统异常: {}", e.getMessage(), e);
        // 对系统内部错误进行脱敏处理，不暴露具体错误信息
        Map<String, Object> response = buildResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "系统内部错误，请联系管理员", null);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    /**
     * 构建统一响应对象
     */
    private Map<String, Object> buildResponse(int code, String message, Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", code);
        response.put("message", message);
        response.put("data", data);
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }
}
