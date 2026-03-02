package com.baidu.cloudsecurity.controller;

import com.baidu.cloudsecurity.cache.CacheKey;
import com.baidu.cloudsecurity.cache.LocalCacheManager;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller("/")
public class CacheController {

    @Resource
    private LocalCacheManager localCacheManager;

    @PostMapping("/getData")
    public List<String> getData(){
        return localCacheManager.get(CacheKey.CHANNEL);
    }
}
