package com.redis.demo.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class RedisService {

    private final RedisTemplate<String, Object> redisTemplate;

    // Key operations
    public void setValue(String key, Object value) {
        ValueOperations<String, Object> ops = redisTemplate.opsForValue();
        ops.set(key, value);
    }

    public void setValueWithTTL(String key, Object value, long ttl, TimeUnit unit) {
        ValueOperations<String, Object> ops = redisTemplate.opsForValue();
        ops.set(key, value, ttl, unit);
        log.debug("Set key {} with TTL {} {}", key, ttl, unit);
    }

    public Object getValue(String key) {
        ValueOperations<String, Object> ops = redisTemplate.opsForValue();
        Object value = ops.get(key);
        log.debug("Get key {}: {}", key, value != null ? "found" : "not found");
        return value;
    }

    public Boolean deleteKey(String key) {
        Boolean result = redisTemplate.delete(key);
        log.debug("Delete key {}: {}", key, result ? "success" : "failed or not exist");
        return result;
    }

    public Boolean hasKey(String key) {
        return redisTemplate.hasKey(key);
    }

    public Boolean expireKey(String key, long timeout, TimeUnit unit) {
        return redisTemplate.expire(key, timeout, unit);
    }

    public Long getExpire(String key, TimeUnit unit) {
        return redisTemplate.getExpire(key, unit);
    }

    // List operations
    public void addToList(String key, Object value) {
        ListOperations<String, Object> ops = redisTemplate.opsForList();
        ops.rightPush(key, value);
    }

    public List<Object> getList(String key) {
        ListOperations<String, Object> ops = redisTemplate.opsForList();
        return ops.range(key, 0, -1);
    }

    public Long getListSize(String key) {
        ListOperations<String, Object> ops = redisTemplate.opsForList();
        return ops.size(key);
    }

    // Hash operations
    public void addToHash(String key, String hashKey, Object value) {
        HashOperations<String, String, Object> ops = redisTemplate.opsForHash();
        ops.put(key, hashKey, value);
    }

    public Object getFromHash(String key, String hashKey) {
        HashOperations<String, String, Object> ops = redisTemplate.opsForHash();
        return ops.get(key, hashKey);
    }

    public Map<String, Object> getHash(String key) {
        HashOperations<String, String, Object> ops = redisTemplate.opsForHash();
        return ops.entries(key);
    }

    // Set operations
    public void addToSet(String key, Object value) {
        SetOperations<String, Object> ops = redisTemplate.opsForSet();
        ops.add(key, value);
    }

    public Set<Object> getSet(String key) {
        SetOperations<String, Object> ops = redisTemplate.opsForSet();
        return ops.members(key);
    }

    // Pattern operations
    public Set<String> getKeysByPattern(String pattern) {
        return redisTemplate.keys(pattern);
    }

    public Long deleteKeysByPattern(String pattern) {
        Set<String> keys = redisTemplate.keys(pattern);
        if (keys != null && !keys.isEmpty()) {
            return redisTemplate.delete(keys);
        }
        return 0L;
    }

    // Cache specific operations
    public void clearAllCache() {
        Set<String> keys = redisTemplate.keys("product_cache:*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
            log.info("Cleared {} cache keys", keys.size());
        }
    }

    public void clearProductCache(Long productId) {
        String pattern = String.format("product_cache:*products*:%d", productId);
        deleteKeysByPattern(pattern);
        log.debug("Cleared cache for product ID: {}", productId);
    }

    public void clearProductListCache() {
        String pattern = "product_cache:*products*";
        deleteKeysByPattern(pattern);
        log.debug("Cleared product list cache");
    }
}
