package com.baidu.cloudsecurity.cache;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class LocalCacheManager {

    /**
     * key -> LoadingCache 实例
     */
    private final Map<CacheKey, LoadingCache<CacheKey, Object>> cacheMap = new EnumMap<>(CacheKey.class);

    /**
     * key -> 对应的 loader
     */
    @Resource
    private Map<CacheKey, CacheLoader<?>> loaders ; // Spring 自动注入所有 CacheLoader Bean

    /**
     * 旁路模式（不走缓存）
     */
    private final Set<CacheKey> bypassKeys = ConcurrentHashMap.newKeySet();

//    public void register(CacheKey key, CacheLoader<?> loader){
//        loaders.put(key,loader);
//    }

    @PostConstruct
    public void init() {

        for (CacheKey key : CacheKey.values()) {

            CacheLoader<?> loader = loaders.get(key);
            if (loader == null) {
                throw new IllegalStateException("Loader not found for key: " + key);
            }

            LoadingCache<CacheKey, Object> cache =
                    Caffeine.newBuilder()
                            .expireAfterWrite(4, TimeUnit.HOURS)
                            .maximumSize(200)
                            .build(k -> loadData(key, loader)); // 或传业务参数

            cacheMap.put(key, cache);
        }
    }


    /**
     * LoadingCache 自动加载逻辑
     */
    private Object loadData(CacheKey key, CacheLoader<?> loader) {
        BaseCacheLoader<?> base = (BaseCacheLoader<?>) loader;
        if (bypassKeys.contains(key)) {
            return base.loadFallback();
        }

        try {
            Object data = base.load();
            if (!base.validate(data)) {
                throw new RuntimeException("Invalid data for key " + key);
            }
            return data;

        } catch (Exception e) {
            log.error("Load cache failed for key {}, fallback to DB", key, e);
            return base.loadFallback();
        }
    }

    /**
     * 业务查询缓存
     */
    @SuppressWarnings("unchecked")
    public <T> T get(CacheKey key) {
//        if (bypassKeys.contains(key)) {
//            return loaders.get(key).load();
//        }
        return (T) cacheMap.get(key).get(key);
    }

    /**
     * 手动刷新（后台按钮操作）
     */
    public void refresh(CacheKey key) {
        cacheMap.get(key).refresh(key);
    }

    /**
     * 清除缓存
     */
    public void invalidate(CacheKey key) {
        cacheMap.get(key).invalidate(key);
    }

    public void enableBypass(CacheKey key) {
        bypassKeys.add(key);
    }

    public void disableBypass(CacheKey key) {
        bypassKeys.remove(key);
    }

    public boolean isBypass(CacheKey key) {
        return bypassKeys.contains(key);
    }
}