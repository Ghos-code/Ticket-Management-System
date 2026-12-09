package com.springboot.dto;

public class UserDTO {
    private String name;
    private Integer age;

    public UserDTO(String name, Integer age) {
        this.name = name;
        this.age = age;
    }

    public UserDTO() {
    }

    public Integer getAge() {
        return age;
    }

    @Override
    public String toString() {
        return "UserDTO{" +
                "name='" + name + '\'' +
                ", age=" + age +
                '}';
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
}
