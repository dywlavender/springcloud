package com.example.cloudjob4serviceProductSearch.product.service;

import org.redisson.Redisson;
import org.redisson.api.RLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.concurrent.locks.Lock;

public class InventoryService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private DistributedLockFactory distributedLockFactory;


    //V9.1 使用redisson 进行
    @Autowired
    private Redisson redisson;
    public String saleRedisson(){
        String retMessage = "";
//        Lock distributedLock = distributedLockFactory.getDistributedLock("redis");
//        distributedLock.lock();
        RLock redis = redisson.getLock("redis");
        redis.lock();
        try {
            String result = stringRedisTemplate.opsForValue().get("inventory001");
            Integer inventoryNumber = result == null ?0:Integer.valueOf(result);
            if(inventoryNumber > 0){
                stringRedisTemplate.opsForValue().set("inventory001",String.valueOf(--inventoryNumber) );
                retMessage = "c成功卖出一个商品，库存剩余：" + inventoryNumber;
                System.out.println(retMessage);
            }else {
                retMessage = "商品都卖完了";
            }
        } finally {
            distributedLock.unlock();
        }
        return retMessage;


    }



//    Lock lock = new RedisDistributedLock(stringRedisTemplate,"zzzz");
    public String sale(){
        String retMessage = "";
        Lock distributedLock = distributedLockFactory.getDistributedLock("redis");
        distributedLock.lock();
        try {
            String result = stringRedisTemplate.opsForValue().get("inventory001");
            Integer inventoryNumber = result == null ?0:Integer.valueOf(result);
            if(inventoryNumber > 0){
                stringRedisTemplate.opsForValue().set("inventory001",String.valueOf(--inventoryNumber) );
                retMessage = "c成功卖出一个商品，库存剩余：" + inventoryNumber;
                System.out.println(retMessage);
            }else {
                retMessage = "商品都卖完了";
            }
        } finally {
            distributedLock.unlock();
        }
        return retMessage;


    }
}
