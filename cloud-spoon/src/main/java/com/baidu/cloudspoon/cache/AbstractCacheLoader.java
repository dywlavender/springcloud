package com.baidu.cloudspoon.cache;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;

import java.util.List;
import java.util.concurrent.TimeUnit;

public abstract class AbstractCacheLoader<T> implements CacheLoader<T>{

    private LoadingCache<CacheKey, T> loadingCache;

    public T Autoload(){
        return this.load();
    }

    public LoadingCache<CacheKey, T> createLoadingCache(){
        if (loadingCache == null){
            loadingCache =  Caffeine.newBuilder()
                    .expireAfterWrite(2, TimeUnit.MINUTES)
                    .maximumSize(10)
                    .build(k -> this.Autoload());
        }
        return loadingCache;
    }

}
