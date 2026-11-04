package com.example.banjiguanli.common;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public Result<Void> handleBiz(BizException e) {
        log.warn("业务异常：{}", e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleInvalid(MethodArgumentNotValidException e) {
        return Result.error(ErrorCode.BAD_REQUEST, toMessage(e.getBindingResult()));
    }

    @ExceptionHandler(BindException.class)
    public Result<Void> handleBind(BindException e) {
        return Result.error(ErrorCode.BAD_REQUEST, toMessage(e.getBindingResult()));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Void> handleConstraint(ConstraintViolationException e) {
        return Result.error(ErrorCode.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<Void> handleUnreadable(HttpMessageNotReadableException e) {
        return Result.error(ErrorCode.BAD_REQUEST, "请求参数格式错误");
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleOther(Exception e) {
        log.error("服务器异常", e);
        return Result.error(ErrorCode.SERVER_ERROR, "服务器内部错误，请联系管理员");
    }

    private String toMessage(BindingResult result) {
        FieldError error = result.getFieldErrors().stream().findFirst().orElse(null);
        if (error == null) {
            return "参数校验失败";
        }
        String field = error.getField();
        String prefix = "";
        if (field.startsWith("rows[") && field.contains("]")) {
            int index = Integer.parseInt(field.substring(5, field.indexOf(']')));
            prefix = "第 " + (index + 1) + " 行：";
            field = field.substring(field.indexOf(']') + 1);
            if (field.startsWith(".")) {
                field = field.substring(1);
            }
        }
        return prefix + field + " " + error.getDefaultMessage();
    }
}
