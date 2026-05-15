package com.everything.system.service.impl;

import com.everything.common.exception.ServiceException;
import com.everything.system.service.CacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 缓存管理服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CacheServiceImpl implements CacheService {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final int MAX_KEY_LIMIT = 100;

    @Override
    public Map<String, Object> getCacheInfo() {
        try {
            Properties info = redisTemplate.execute((RedisCallback<Properties>) RedisConnection::info);
            if (info == null) {
                return Map.of();
            }

            Map<String, Object> cacheInfo = new LinkedHashMap<>();
            cacheInfo.put("redisVersion", info.getProperty("redis_version", ""));
            cacheInfo.put("usedMemory", info.getProperty("used_memory_human", ""));
            cacheInfo.put("usedMemoryPeak", info.getProperty("used_memory_peak_human", ""));
            cacheInfo.put("uptimeInDays", info.getProperty("uptime_in_days", ""));
            cacheInfo.put("connectedClients", info.getProperty("connected_clients", ""));
            cacheInfo.put("blockedClients", info.getProperty("blocked_clients", ""));
            cacheInfo.put("instantaneousOpsPerSec", info.getProperty("instantaneous_ops_per_sec", ""));
            cacheInfo.put("keyspaceHits", info.getProperty("keyspace_hits", ""));
            cacheInfo.put("keyspaceMisses", info.getProperty("keyspace_misses", ""));
            cacheInfo.put("usedCpuSys", info.getProperty("used_cpu_sys", ""));
            cacheInfo.put("usedCpuUser", info.getProperty("used_cpu_user", ""));

            // 获取数据库键数
            Properties dbInfo = redisTemplate.execute((RedisCallback<Properties>) RedisConnection::info);
            if (dbInfo != null) {
                long totalKeys = 0;
                for (String key : dbInfo.stringPropertyNames()) {
                    if (key.startsWith("db")) {
                        String value = dbInfo.getProperty(key, "0");
                        String[] parts = value.split(",");
                        for (String part : parts) {
                            if (part.startsWith("keys=")) {
                                totalKeys += Long.parseLong(part.substring(5));
                            }
                        }
                        cacheInfo.put(key, value);
                    }
                }
                cacheInfo.put("totalKeys", totalKeys);
            }

            return cacheInfo;
        } catch (Exception e) {
            log.error("获取Redis缓存信息失败", e);
            throw new ServiceException("获取缓存信息失败: " + e.getMessage());
        }
    }

    @Override
    public List<String> getCacheKeys(String pattern) {
        try {
            String searchPattern = (pattern == null || pattern.isBlank()) ? "*" : pattern;
            Set<String> keys = redisTemplate.keys(searchPattern);
            if (keys == null || keys.isEmpty()) {
                return List.of();
            }
            return keys.stream()
                    .limit(MAX_KEY_LIMIT)
                    .sorted()
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取缓存键列表失败, pattern={}", pattern, e);
            throw new ServiceException("获取缓存键列表失败: " + e.getMessage());
        }
    }

    @Override
    public Object getCacheValue(String key) {
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.error("获取缓存值失败, key={}", key, e);
            throw new ServiceException("获取缓存值失败: " + e.getMessage());
        }
    }

    @Override
    public void deleteCacheKey(String key) {
        try {
            redisTemplate.delete(key);
            log.info("删除缓存键成功: {}", key);
        } catch (Exception e) {
            log.error("删除缓存键失败, key={}", key, e);
            throw new ServiceException("删除缓存键失败: " + e.getMessage());
        }
    }

    @Override
    public void clearCache(String pattern) {
        try {
            String searchPattern = (pattern == null || pattern.isBlank()) ? "*" : pattern;
            Set<String> keys = redisTemplate.keys(searchPattern);
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
                log.info("清空缓存成功, pattern={}, count={}", searchPattern, keys.size());
            }
        } catch (Exception e) {
            log.error("清空缓存失败, pattern={}", pattern, e);
            throw new ServiceException("清空缓存失败: " + e.getMessage());
        }
    }
}
