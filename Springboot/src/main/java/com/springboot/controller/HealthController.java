package com.springboot.controller;


import com.springboot.dto.UserDTO;
import com.springboot.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {
    @GetMapping("/api/health")
    public Result<String> hello(UserDTO userDTO){
        System.out.println(userDTO);
        return Result.success("success");
    }
}
