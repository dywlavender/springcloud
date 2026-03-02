package com.baidu.cloudsecurity.cache;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Configuration
public class CacheConfig {

    @Autowired
    private List<CacheLoader<?>> loaders;

    @Bean
    public Map<CacheKey, CacheLoader<?>> loaderMap() {
        return loaders.stream()
                .collect(Collectors.toMap(CacheLoader::key, v -> v));
    }
}
