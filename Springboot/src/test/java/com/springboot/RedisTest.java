package com.springboot;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;

@SpringBootTest
class RedisTest {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Test
    void testRedisConnection() {
        // 写入一个带 60 秒过期时间的测试 Key
        stringRedisTemplate.opsForValue().set("ticket:test", "hello-redis", Duration.ofSeconds(60));
        // 再读出来打印
        String val = stringRedisTemplate.opsForValue().get("ticket:test");
        System.out.println("从 Redis 读到的值: " + val);
    }
}