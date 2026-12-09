package com.springboot.exception;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCode {
    BAD_REQUEST(400,"请求参数不合法"),
    TICKET_NOT_FOUND(40401,"工单不存在"),
    SYSTEM_ERROR(500,"系统繁忙，请稍后重试");
    private final Integer code;
    private final String message;
}
