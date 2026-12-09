package com.springboot.controller;

import com.springboot.common.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
public class UserController{
//    @RequestMapping(value="/asd/1",method={RequestMethod.GET,RequestMethod.POST})
    @GetMapping("/userget/{name}")
    public Result<String> getUserid(@PathVariable("name") String name){
        if(!"牢a".equals(name)){
            return Result.fail(404,"用户不存在");
        }else{
            System.out.println("查找用户name:"+name);
            return Result.success("success");
        }
    }
    @GetMapping("/user")
    public String getAll(){
        System.out.println("查找所有用户信息");
        return "successful";
    }
    @PostMapping("/user/alter")
    public String ADDUser(@RequestParam String username){
        System.out.println("增加用户信息:"+username);
        return "successful";
    }
    @DeleteMapping("/user/{id}")
    public String deleteUser(@PathVariable("id") String id){
        System.out.println("删除用户信息:"+id);
        return "successful";
    }
    @PutMapping("/user")
    public String updateUser(@RequestParam("id") String id){
        System.out.println("修改用户信息:"+id);
        return "successful";
    }
}
