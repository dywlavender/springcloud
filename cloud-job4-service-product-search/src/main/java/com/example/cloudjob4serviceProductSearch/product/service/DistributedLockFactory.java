package com.example.cloudjob4serviceProductSearch.product.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

@Component
public class DistributedLockFactory {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    private String lockName;
    private String uuidValue;
    public DistributedLockFactory() {
        this.uuidValue = UUID.randomUUID().toString();
    }

    public Lock getDistributedLock(String lockType){
        if (lockType == null) return null;
        if (lockType.equalsIgnoreCase("REDIS")){
            this.lockName = "redisLock";
            return new RedisDistributedLock(stringRedisTemplate, lockName,uuidValue);
        }else if (lockType.equalsIgnoreCase("MYSQL")){
            return null;
        } else if (lockType.equalsIgnoreCase("ZOOKEEPER")) {
            return null;
        }
        return null;


    }
}
