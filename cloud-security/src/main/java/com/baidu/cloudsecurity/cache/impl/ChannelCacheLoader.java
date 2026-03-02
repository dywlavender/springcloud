package com.baidu.cloudsecurity.cache.impl;


import com.baidu.cloudsecurity.cache.BaseCacheLoader;
import com.baidu.cloudsecurity.cache.CacheKey;
import com.baidu.cloudsecurity.cache.CacheLoader;
//import com.baidu.cloudsecurity.cache.LocalCacheManager;
import com.baidu.cloudsecurity.cache.LocalCacheManager;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ChannelCacheLoader extends BaseCacheLoader<List<String>> {

//    @Resource
//    private ChannelMapper ChannelMapperchannelMapper;
    @Override
    public CacheKey key() {
        return CacheKey.CHANNEL;
    }
//    @Resource
//    private LocalCacheManager cacheManager;

//    @PostConstructnstruct
//    @PostConstruct
//    public void register() {
//        cacheManager.register(this.key(), this);
//    }

    @Override
    public List<String> load() {
        ArrayList<String> strings = new ArrayList<>();
        strings.add("1");
        strings.add("2");
//        return ChannelTreeBuilder.build(list);
        return strings;
    }


}
