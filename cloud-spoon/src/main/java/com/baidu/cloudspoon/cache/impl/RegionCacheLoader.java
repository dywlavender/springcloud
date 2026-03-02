package com.baidu.cloudspoon.cache.impl;



import com.baidu.cloudspoon.cache.CacheKey;
import com.baidu.cloudspoon.cache.CacheLoader;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class RegionCacheLoader implements CacheLoader<List<String>> {

    private LoadingCache<CacheKey, List<String>> loadingCache;

    @Override
    public CacheKey key() {
        return CacheKey.REGION;
    }

    @Override
    public LoadingCache<CacheKey, List<String>> createLoadingCache(){
        if (loadingCache == null){
            loadingCache =  Caffeine.newBuilder()
                    .expireAfterWrite(2, TimeUnit.MINUTES)
                    .maximumSize(10)
                    .build(k -> this.Autoload());
        }
        return loadingCache;
    }

    public List<String> Autoload(){
        log.info("缓存数据初始化或者数据过期，从DB加载数据");
        return this.load();
    }

    @Override
    public List<String> load() {
        ArrayList<String> strings = new ArrayList<>();
        strings.add("地区: " + UUID.randomUUID().toString());
        log.info("地区 -- 从DB查询数据");
        return strings;
    }


}
