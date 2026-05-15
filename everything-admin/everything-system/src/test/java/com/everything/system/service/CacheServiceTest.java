package com.everything.system.service;

import com.everything.common.exception.ServiceException;
import com.everything.system.service.impl.CacheServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * CacheService 单元测试
 *
 * TDD 流程:
 * 1. RED - 先写测试，验证测试失败
 * 2. GREEN - 实现代码让测试通过
 * 3. REFACTOR - 重构优化
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CacheService 缓存管理服务测试")
class CacheServiceTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    private CacheServiceImpl cacheService;

    @BeforeEach
    void setUp() {
        cacheService = new CacheServiceImpl(redisTemplate);
    }

    // ========== getCacheInfo 测试 ==========

    @Test
    @DisplayName("getCacheInfo - 返回Redis缓存信息")
    @SuppressWarnings("unchecked")
    void getCacheInfo_returnsRedisInfo() {
        // Given
        Properties info = new Properties();
        info.setProperty("redis_version", "7.0.0");
        info.setProperty("used_memory_human", "1.5M");
        info.setProperty("used_memory_peak_human", "2.0M");
        info.setProperty("uptime_in_days", "30");
        info.setProperty("connected_clients", "5");
        info.setProperty("blocked_clients", "0");
        info.setProperty("instantaneous_ops_per_sec", "100");
        info.setProperty("keyspace_hits", "5000");
        info.setProperty("keyspace_misses", "200");
        info.setProperty("used_cpu_sys", "10.5");
        info.setProperty("used_cpu_user", "20.3");

        when(redisTemplate.execute(any(RedisCallback.class)))
                .thenReturn(info);

        // When
        Map<String, Object> result = cacheService.getCacheInfo();

        // Then
        assertThat(result).isNotNull();
        assertThat(result.get("redisVersion")).isEqualTo("7.0.0");
        assertThat(result.get("usedMemory")).isEqualTo("1.5M");
        assertThat(result.get("usedMemoryPeak")).isEqualTo("2.0M");
        assertThat(result.get("uptimeInDays")).isEqualTo("30");
        assertThat(result.get("connectedClients")).isEqualTo("5");
        assertThat(result.get("blockedClients")).isEqualTo("0");
        assertThat(result.get("instantaneousOpsPerSec")).isEqualTo("100");
        assertThat(result.get("keyspaceHits")).isEqualTo("5000");
        assertThat(result.get("keyspaceMisses")).isEqualTo("200");
        assertThat(result.get("usedCpuSys")).isEqualTo("10.5");
        assertThat(result.get("usedCpuUser")).isEqualTo("20.3");
    }

    @Test
    @DisplayName("getCacheInfo - 包含数据库键数统计")
    @SuppressWarnings("unchecked")
    void getCacheInfo_includesKeyCount() {
        // Given
        Properties info = new Properties();
        info.setProperty("redis_version", "7.0.0");
        info.setProperty("db0", "keys=100,expires=10,avg_ttl=1000");
        info.setProperty("db1", "keys=50,expires=5,avg_ttl=500");

        when(redisTemplate.execute(any(RedisCallback.class)))
                .thenReturn(info);

        // When
        Map<String, Object> result = cacheService.getCacheInfo();

        // Then
        assertThat(result.get("totalKeys")).isEqualTo(150L);
        assertThat(result.get("db0")).isEqualTo("keys=100,expires=10,avg_ttl=1000");
        assertThat(result.get("db1")).isEqualTo("keys=50,expires=5,avg_ttl=500");
    }

    @Test
    @DisplayName("getCacheInfo - Redis返回null时返回空Map")
    @SuppressWarnings("unchecked")
    void getCacheInfo_returnsEmptyMapWhenRedisReturnsNull() {
        // Given
        when(redisTemplate.execute(any(RedisCallback.class)))
                .thenReturn(null);

        // When
        Map<String, Object> result = cacheService.getCacheInfo();

        // Then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("getCacheInfo - Redis异常时抛出ServiceException")
    @SuppressWarnings("unchecked")
    void getCacheInfo_throwsServiceExceptionOnError() {
        // Given
        when(redisTemplate.execute(any(RedisCallback.class)))
                .thenThrow(new RuntimeException("Redis connection failed"));

        // When & Then
        assertThatThrownBy(() -> cacheService.getCacheInfo())
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("获取缓存信息失败");
    }

    // ========== getCacheKeys 测试 ==========

    @Test
    @DisplayName("getCacheKeys - 返回匹配模式的键列表")
    void getCacheKeys_returnsMatchingKeys() {
        // Given
        Set<String> keys = new LinkedHashSet<>(List.of("admin:token:abc", "admin:token:def", "admin:token:ghi"));
        when(redisTemplate.keys("admin:token:*")).thenReturn(keys);

        // When
        List<String> result = cacheService.getCacheKeys("admin:token:*");

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(3);
        assertThat(result).containsExactly("admin:token:abc", "admin:token:def", "admin:token:ghi");
    }

    @Test
    @DisplayName("getCacheKeys - pattern为null时使用通配符")
    void getCacheKeys_usesWildcardWhenPatternIsNull() {
        // Given
        Set<String> keys = new LinkedHashSet<>(List.of("key1", "key2"));
        when(redisTemplate.keys("*")).thenReturn(keys);

        // When
        List<String> result = cacheService.getCacheKeys(null);

        // Then
        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("getCacheKeys - pattern为空白时使用通配符")
    void getCacheKeys_usesWildcardWhenPatternIsBlank() {
        // Given
        Set<String> keys = new LinkedHashSet<>(List.of("key1"));
        when(redisTemplate.keys("*")).thenReturn(keys);

        // When
        List<String> result = cacheService.getCacheKeys("  ");

        // Then
        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("getCacheKeys - 无匹配键时返回空列表")
    void getCacheKeys_returnsEmptyListWhenNoKeys() {
        // Given
        when(redisTemplate.keys("nonexistent:*")).thenReturn(Collections.emptySet());

        // When
        List<String> result = cacheService.getCacheKeys("nonexistent:*");

        // Then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("getCacheKeys - keys返回null时返回空列表")
    void getCacheKeys_returnsEmptyListWhenKeysNull() {
        // Given
        when(redisTemplate.keys(anyString())).thenReturn(null);

        // When
        List<String> result = cacheService.getCacheKeys("test:*");

        // Then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("getCacheKeys - 结果按字母排序")
    void getCacheKeys_returnsSortedKeys() {
        // Given
        Set<String> keys = new LinkedHashSet<>(List.of("zeta", "alpha", "beta"));
        when(redisTemplate.keys("*")).thenReturn(keys);

        // When
        List<String> result = cacheService.getCacheKeys("*");

        // Then
        assertThat(result).containsExactly("alpha", "beta", "zeta");
    }

    @Test
    @DisplayName("getCacheKeys - 键数量超过限制时截断")
    void getCacheKeys_limitsToMaxKeyLimit() {
        // Given - 创建超过100个键
        Set<String> keys = new LinkedHashSet<>();
        for (int i = 0; i < 150; i++) {
            keys.add("key:" + i);
        }
        when(redisTemplate.keys("*")).thenReturn(keys);

        // When
        List<String> result = cacheService.getCacheKeys("*");

        // Then
        assertThat(result).hasSize(100);
    }

    @Test
    @DisplayName("getCacheKeys - Redis异常时抛出ServiceException")
    void getCacheKeys_throwsServiceExceptionOnError() {
        // Given
        when(redisTemplate.keys(anyString())).thenThrow(new RuntimeException("Redis error"));

        // When & Then
        assertThatThrownBy(() -> cacheService.getCacheKeys("test:*"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("获取缓存键列表失败");
    }

    // ========== getCacheValue 测试 ==========

    @Test
    @DisplayName("getCacheValue - 返回指定键的值")
    void getCacheValue_returnsValue() {
        // Given
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("admin:token:abc")).thenReturn("user123");

        // When
        Object result = cacheService.getCacheValue("admin:token:abc");

        // Then
        assertThat(result).isEqualTo("user123");
    }

    @Test
    @DisplayName("getCacheValue - 键不存在时返回null")
    void getCacheValue_returnsNullWhenKeyNotFound() {
        // Given
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("nonexistent")).thenReturn(null);

        // When
        Object result = cacheService.getCacheValue("nonexistent");

        // Then
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("getCacheValue - Redis异常时抛出ServiceException")
    void getCacheValue_throwsServiceExceptionOnError() {
        // Given
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(anyString())).thenThrow(new RuntimeException("Redis error"));

        // When & Then
        assertThatThrownBy(() -> cacheService.getCacheValue("test"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("获取缓存值失败");
    }

    // ========== deleteCacheKey 测试 ==========

    @Test
    @DisplayName("deleteCacheKey - 成功删除缓存键")
    void deleteCacheKey_deletesKey() {
        // Given
        when(redisTemplate.delete("admin:token:abc")).thenReturn(true);

        // When
        cacheService.deleteCacheKey("admin:token:abc");

        // Then
        verify(redisTemplate, times(1)).delete("admin:token:abc");
    }

    @Test
    @DisplayName("deleteCacheKey - Redis异常时抛出ServiceException")
    void deleteCacheKey_throwsServiceExceptionOnError() {
        // Given
        when(redisTemplate.delete(anyString())).thenThrow(new RuntimeException("Redis error"));

        // When & Then
        assertThatThrownBy(() -> cacheService.deleteCacheKey("test"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("删除缓存键失败");
    }

    // ========== clearCache 测试 ==========

    @Test
    @DisplayName("clearCache - 清空匹配模式的所有缓存")
    void clearCache_deletesMatchingKeys() {
        // Given
        Set<String> keys = new LinkedHashSet<>(List.of("admin:token:abc", "admin:token:def"));
        when(redisTemplate.keys("admin:token:*")).thenReturn(keys);
        when(redisTemplate.delete(keys)).thenReturn(2L);

        // When
        cacheService.clearCache("admin:token:*");

        // Then
        verify(redisTemplate, times(1)).delete(keys);
    }

    @Test
    @DisplayName("clearCache - pattern为null时清空所有缓存")
    void clearCache_usesWildcardWhenPatternIsNull() {
        // Given
        Set<String> keys = new LinkedHashSet<>(List.of("key1", "key2"));
        when(redisTemplate.keys("*")).thenReturn(keys);
        when(redisTemplate.delete(keys)).thenReturn(2L);

        // When
        cacheService.clearCache(null);

        // Then
        verify(redisTemplate, times(1)).delete(keys);
    }

    @Test
    @DisplayName("clearCache - 无匹配键时不执行删除")
    void clearCache_doesNotDeleteWhenNoKeys() {
        // Given
        when(redisTemplate.keys("nonexistent:*")).thenReturn(Collections.emptySet());

        // When
        cacheService.clearCache("nonexistent:*");

        // Then
        verify(redisTemplate, never()).delete(any(Set.class));
    }

    @Test
    @DisplayName("clearCache - keys返回null时不执行删除")
    void clearCache_doesNotDeleteWhenKeysNull() {
        // Given
        when(redisTemplate.keys(anyString())).thenReturn(null);

        // When
        cacheService.clearCache("test:*");

        // Then
        verify(redisTemplate, never()).delete(any(Set.class));
    }

    @Test
    @DisplayName("clearCache - Redis异常时抛出ServiceException")
    void clearCache_throwsServiceExceptionOnError() {
        // Given
        when(redisTemplate.keys(anyString())).thenThrow(new RuntimeException("Redis error"));

        // When & Then
        assertThatThrownBy(() -> cacheService.clearCache("test:*"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("清空缓存失败");
    }
}
