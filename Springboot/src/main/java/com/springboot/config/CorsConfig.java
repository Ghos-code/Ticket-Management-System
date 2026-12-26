package com.springboot.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // 对所有后端接口生效
                .allowedOriginPatterns("http://localhost:*", "http://127.0.0.1:*") // 放行本地前端端口（含 5173）
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS") // 放行常用请求方式及预检请求
                .allowedHeaders("*") // 允许携带任意请求头（如 Content-Type、X-User-Id、Authorization）
                .allowCredentials(true) // 允许携带凭证（Cookie / 鉴权信息）
                .maxAge(3600); // 预检请求结果缓存 1 小时，减少重复 OPTIONS 请求
    }
}