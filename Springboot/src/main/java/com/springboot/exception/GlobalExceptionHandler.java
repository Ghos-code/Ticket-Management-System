package com.springboot.exception;


import com.springboot.common.Result;
import jakarta.validation.constraints.Null;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)//参数校验失败
    public Result<Void> handleValidException(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldError()!= null
                ? e.getBindingResult().getFieldError().getDefaultMessage()
                : ErrorCode.BAD_REQUEST.getMessage();
        log.warn("参数校验失败:{}",msg);
        return Result.fail(400,msg);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)//缺少必要参数
    public Result<Void> handleMissingParam(MissingServletRequestParameterException e) {
        String msg = "缺少必传参数: " + e.getParameterName();
        log.warn(msg);
        return Result.fail(400,msg);
    }
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常:code={},message={}",e.getCode(),e.getMessage());
        return Result.fail(e.getCode(),e.getMessage());
    }
    @ExceptionHandler(Exception.class)//未知异常，针对所有异常
    public Result<Void> handleOtherException(Exception e) {
        log.warn("系统未知错误，请联系管理员",e);
        return Result.fail(ErrorCode.SYSTEM_ERROR.getCode(), ErrorCode.SYSTEM_ERROR.getMessage());
    }
}
