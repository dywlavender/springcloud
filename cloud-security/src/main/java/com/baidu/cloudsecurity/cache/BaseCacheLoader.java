package com.baidu.cloudsecurity.cache;

public abstract class BaseCacheLoader<T> implements CacheLoader<T> {

    /**
     * 加载失败时兜底操作（默认还是 DB）
     */
    public T loadFallback() {
        return load();
    }
}
