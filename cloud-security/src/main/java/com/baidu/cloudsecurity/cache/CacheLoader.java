package com.baidu.cloudsecurity.cache;

public interface CacheLoader<T> {
     CacheKey key();
    /**
     * 加载数据
     */
    T load();

    /**
     * 校验数据
     */
    default boolean validate(Object data) {
        return data != null;
    }
}