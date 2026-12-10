package com.springboot.controller;


import com.springboot.dto.UserDTO;
import com.springboot.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class HealthController {
    @GetMapping("/api/health")
    public Result<String> hello(UserDTO userDTO){
        log.info("健康检查口被调用,status={}","OK");
        return Result.success("success");
    }
}
