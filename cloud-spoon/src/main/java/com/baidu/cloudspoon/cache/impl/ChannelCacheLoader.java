package com.baidu.cloudspoon.cache.impl;



import com.baidu.cloudspoon.cache.AbstractCacheLoader;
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
public class ChannelCacheLoader extends AbstractCacheLoader<List<String>> {

    private LoadingCache<CacheKey, List<String>> loadingCache;

    @Override
    public CacheKey key() {
        return CacheKey.CHANNEL;
    }

    @Override
    public LoadingCache<CacheKey, List<String>> createLoadingCache(){
        if (loadingCache == null){
            loadingCache =  Caffeine.newBuilder()
                    .expireAfterWrite(4, TimeUnit.HOURS)
                    .maximumSize(10)
                    .build(k -> this.load());
        }
        return loadingCache;
    }

    @Override
    public List<String> load() {
        ArrayList<String> strings = new ArrayList<>();
        strings.add("渠道: " + UUID.randomUUID().toString());
        log.info("渠道 -- 从DB查询数据");
//        return ChannelTreeBuilder.build(list);
        return strings;
    }


}
