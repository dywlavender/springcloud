package com.baidu.cloudspoon.cache;


import com.github.benmanes.caffeine.cache.LoadingCache;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Component
public class LocalCacheManager {

    /**
     * key -> LoadingCache 实例
     */
    private final Map<CacheKey, LoadingCache<CacheKey, ?>> cacheMap = new EnumMap<>(CacheKey.class);

    @Resource
    private List<CacheLoader<?>> loaders;
    /**
     * key -> 对应的 loader
     */
    private Map<CacheKey,CacheLoader<?>> loaderMap ; // Spring 自动注入所有 CacheLoader Bean

    /**
     * 旁路模式（不走缓存）--改为表存储
     */
    private final Set<CacheKey> bypassKeys = ConcurrentHashMap.newKeySet();


    @PostConstruct
    public void init() {
        this.loaderMap = Map.copyOf(loaders.stream()
                .collect(Collectors.toMap(CacheLoader::key, v -> v)));

        for (CacheLoader<?>  loader : loaderMap.values()) {
            cacheMap.put(loader.key(), loader.createLoadingCache());
        }
    }



    /**
     * 业务查询缓存
     */
    @SuppressWarnings("unchecked")
    public <T> T get(CacheKey key) {
        if (bypassKeys.contains(key)) {
            log.info("进入旁路模式，直接查询DB返回");
            CacheLoader<T> cacheLoader = (CacheLoader<T>) loaderMap.get(key);
            return cacheLoader.load();
        }
        log.info("直接查询缓存返回");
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

    /**
     * 改为查询表
     * @param key
     */
    public void enableBypass(CacheKey key) {
        bypassKeys.add(key);
    }

    /**
     * 改为查询表
     * @param key
     */
    public void disableBypass(CacheKey key) {
        bypassKeys.remove(key);
    }

    /**
     * 改为查询表
     * @param key
     */
    public boolean isBypass(CacheKey key) {
        return bypassKeys.contains(key);
    }
}