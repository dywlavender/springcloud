package com.baidu.cloudspoon.controller;


import com.baidu.cloudspoon.cache.CacheRequest;
import com.baidu.cloudspoon.cache.LocalCacheManager;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/cache")
public class CacheController {

    @Resource
    private LocalCacheManager localCacheManager;

    @PostMapping("/getData")
    public List<String> getData(@RequestBody CacheRequest request){
        return localCacheManager.get(request.getKey());
    }


    /**
     * 手动刷新（后台按钮操作）
     */
    @PostMapping("/refresh")
    public void refresh(@RequestBody CacheRequest request) {
        localCacheManager.refresh(request.getKey());
    }

    /**
     * 清除缓存
     */
    @PostMapping("/invalidate")
    public void invalidate(@RequestBody CacheRequest request) {
        localCacheManager.invalidate(request.getKey());
    }


    @PostMapping("/enableBypass")
    public void enableBypass(@RequestBody CacheRequest request) {
        localCacheManager.enableBypass(request.getKey());
    }
    @PostMapping("/disableBypass")
    public void disableBypass(@RequestBody CacheRequest request) {
        localCacheManager.disableBypass(request.getKey());
    }

    @PostMapping("/isBypass")
    public boolean isBypass(@RequestBody CacheRequest request) {
        return localCacheManager.isBypass(request.getKey());
    }
}
