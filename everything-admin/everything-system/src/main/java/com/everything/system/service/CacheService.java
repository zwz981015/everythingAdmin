package com.everything.system.service;

import java.util.List;
import java.util.Map;

/**
 * 缓存管理服务
 */
public interface CacheService {

    /**
     * 获取Redis缓存信息
     */
    Map<String, Object> getCacheInfo();

    /**
     * 获取缓存键列表
     */
    List<String> getCacheKeys(String pattern);

    /**
     * 获取缓存值
     */
    Object getCacheValue(String key);

    /**
     * 删除缓存键
     */
    void deleteCacheKey(String key);

    /**
     * 清空匹配模式的缓存
     */
    void clearCache(String pattern);
}
