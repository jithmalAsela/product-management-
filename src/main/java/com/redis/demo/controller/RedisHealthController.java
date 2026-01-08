package com.redis.demo.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
@Slf4j
public class RedisHealthController {

    private final RedisConnectionFactory redisConnectionFactory;

    @GetMapping("/redis")
    public ResponseEntity<Map<String, Object>> checkRedisHealth() {
        Map<String, Object> health = new HashMap<>();
        health.put("timestamp", LocalDateTime.now().toString());
        health.put("service", "Redis");

        try (RedisConnection connection = redisConnectionFactory.getConnection()) {
            String pong = connection.ping();

            if ("PONG".equals(pong)) {
                Long dbSize = connection.dbSize();
                String info = connection.info("server").getProperty("redis_version");

                health.put("status", "UP");
                health.put("response", pong);
                health.put("keys", dbSize);
                health.put("version", info);
                health.put("message", "Redis is running properly");

                log.info("Redis health check: UP - {} keys, version {}", dbSize, info);
                return ResponseEntity.ok(health);
            } else {
                health.put("status", "DOWN");
                health.put("response", pong);
                health.put("message", "Redis responded with unexpected value");

                log.warn("Redis health check: DOWN - unexpected response: {}", pong);
                return ResponseEntity.status(503).body(health);
            }
        } catch (Exception e) {
            log.error("Redis health check failed", e);

            health.put("status", "DOWN");
            health.put("error", e.getMessage());
            health.put("message", "Cannot connect to Redis");

            return ResponseEntity.status(503).body(health);
        }
    }

    @GetMapping("/simple")
    public ResponseEntity<String> simpleHealth() {
        return ResponseEntity.ok("Application is healthy");
    }
}
