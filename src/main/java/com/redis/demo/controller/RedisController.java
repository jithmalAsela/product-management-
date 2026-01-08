package com.redis.demo.controller;

import com.redis.demo.service.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/redis")
@RequiredArgsConstructor
@Slf4j
public class RedisController {

    private final RedisService redisService;
    private final RedisConnectionFactory redisConnectionFactory;

    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getRedisInfo() {
        Map<String, Object> info = new HashMap<>();

        // Get connection info
        info.put("host", redisConnectionFactory.getConnection().getClientName());
        info.put("isConnected", redisConnectionFactory.getConnection().isClosed() ? "No" : "Yes");

        // Get some keys
        Set<String> keys = redisService.getKeysByPattern("*");
        info.put("totalKeys", keys.size());
        info.put("keys", keys.stream().limit(10).toList());

        return ResponseEntity.ok(info);
    }

    @GetMapping("/cache/stats")
    public ResponseEntity<Map<String, Object>> getCacheStats() {
        Map<String, Object> stats = new HashMap<>();

        // Count keys by pattern
        Set<String> productKeys = redisService.getKeysByPattern("product:*");
        Set<String> cacheKeys = redisService.getKeysByPattern("*cache*");

        stats.put("totalProductKeys", productKeys.size());
        stats.put("totalCacheKeys", cacheKeys.size());
        stats.put("totalKeys", productKeys.size() + cacheKeys.size());

        return ResponseEntity.ok(stats);
    }

    @PostMapping("/cache/clear")
    public ResponseEntity<String> clearCache() {
        redisService.clearAllCache();
        return ResponseEntity.ok("Cache cleared successfully");
    }

    @PostMapping("/cache/clear/{pattern}")
    public ResponseEntity<Map<String, Object>> clearCacheByPattern(@PathVariable String pattern) {
        Long deleted = redisService.deleteKeysByPattern(pattern);
        Map<String, Object> response = new HashMap<>();
        response.put("pattern", pattern);
        response.put("deletedKeys", deleted);
        response.put("message", "Cache cleared successfully");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/cache/key/{key}")
    public ResponseEntity<Map<String, Object>> getCacheValue(@PathVariable String key) {
        Map<String, Object> response = new HashMap<>();
        Object value = redisService.getValue(key);

        response.put("key", key);
        response.put("exists", value != null);
        response.put("value", value);

        if (value != null) {
            response.put("type", value.getClass().getSimpleName());
        }

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/cache/key/{key}")
    public ResponseEntity<Map<String, Object>> deleteCacheKey(@PathVariable String key) {
        Boolean deleted = redisService.deleteKey(key);
        Map<String, Object> response = new HashMap<>();
        response.put("key", key);
        response.put("deleted", deleted);
        response.put("message", deleted ? "Key deleted successfully" : "Key not found");
        return ResponseEntity.ok(response);
    }
}
