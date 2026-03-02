package com.baidu.cloudspoon.cache;

import lombok.Getter;

@Getter
public enum CacheKey {
    CHANNEL("渠道"),
    REGION("地区");

    private final String desc;
    CacheKey(String desc){
        this.desc = desc;
    }
}
