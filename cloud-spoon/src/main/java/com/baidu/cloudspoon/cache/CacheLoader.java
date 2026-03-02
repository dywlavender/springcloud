package com.baidu.cloudspoon.cache;


import com.github.benmanes.caffeine.cache.LoadingCache;

public interface CacheLoader<T> {
     CacheKey key();
    /**
     * 加载数据
     */
    T load();

    LoadingCache<CacheKey, T> createLoadingCache();
}