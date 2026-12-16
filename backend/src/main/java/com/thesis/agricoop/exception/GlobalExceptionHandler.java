package com.thesis.agricoop.exception;

import com.thesis.agricoop.common.Result;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Result<Void>> handleResponseStatusException(
            ResponseStatusException e) {

        // 获取异常状态码
        int code = e.getStatusCode().value();

        // 获取异常提示信息
        String message = e.getReason();

        // 封装失败结果
        Result<Void> result = Result.error(code, message);

        // 返回给前端
        return ResponseEntity.status(code).body(result);
    }
    // 处理参数校验异常
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Void>> handleValidationException(
            MethodArgumentNotValidException e) {

        // 获取第一个校验失败的字段
        FieldError fieldError = e.getBindingResult().getFieldError();

        // 获取注解中填写的错误提示
        String message = fieldError == null
                ? "参数校验失败"
                : fieldError.getDefaultMessage();

        // 封装错误信息
        Result<Void> result = Result.error(400, message);

        // 返回给前端
        return ResponseEntity.badRequest().body(result);
    }
}
