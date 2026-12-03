package com.springboot.common;

import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalTime;


public class Result<T>{
    private Integer code;
    private String message;
    private T data;
    private LocalTime timestamp;
    public Result(){}
    public Result(Integer code, String message, T data, LocalTime timestamp){
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = timestamp;
    }
    public static <T>  Result<T> success(T data){
        return new Result<T>(200,"success",data, LocalTime.now());
    }
    public static <T> Result<T> success(){
        return new Result<T>(200,"success",null, LocalTime.now());
    }
    public static <T> Result<T> fail(Integer code,String message){
        return new Result<T>(code,message,null,LocalTime.now());
    }
    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public LocalTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalTime timestamp) {
        this.timestamp = timestamp;
    }
}
