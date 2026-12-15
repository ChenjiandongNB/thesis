package com.thesis.agricoop.exception;

import com.thesis.agricoop.common.Result;
import org.springframework.http.ResponseEntity;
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
}
