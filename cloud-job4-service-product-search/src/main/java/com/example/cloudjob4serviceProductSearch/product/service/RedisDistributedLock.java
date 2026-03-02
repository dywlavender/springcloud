package com.example.cloudjob4serviceProductSearch.product.service;

import cn.hutool.core.lang.UUID;
import org.springframework.cloud.commons.util.IdUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.util.Arrays;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;

public class RedisDistributedLock implements Lock {

    private StringRedisTemplate redisTemplate;
    private String lockName;
    private String uuidValue;
    private long expireTime;

    public RedisDistributedLock(StringRedisTemplate redisTemplate, String lockName,String uuidValue) {
        this.redisTemplate = redisTemplate;
        this.lockName = lockName;
        this.uuidValue = uuidValue +":"+Thread.currentThread().getId();
        this.expireTime = 50L;
    }

    @Override
    public void lock() {
        tryLock();
    }

    @Override
    public void lockInterruptibly() throws InterruptedException {

    }

    @Override
    public boolean tryLock() {
        try {
            tryLock(-1L,TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        return false;
    }

    @Override
    public boolean tryLock(long time, TimeUnit unit) throws InterruptedException {
        if (time == -1L){
            String script =
                    "if redis.call('exists',KEYS[1]) ==0 or redis.call('hexists',KEYS[1],ARGV[1])==1 then" +
                        "redis.call('hincrby',KEYS[1],ARGV[1],1)" +
                        "redis.call('expire',KEYS[1],ARGV[2])" +
                        "return 1" +
                    "else " +
                        "return 0" +
                    "end";
            System.out.println("lockName:"+lockName+",uuidValue:"+uuidValue);
            while (!redisTemplate.execute(new DefaultRedisScript<>(script,Boolean.class),
                    Arrays.asList(lockName),uuidValue,String.valueOf(expireTime))){
                try {
                    TimeUnit.MILLISECONDS.sleep(60);
                }catch (InterruptedException e){
                    e.printStackTrace();
                }
            }
            resetExpireTime();
            return true;

        }
        return false;
    }

    @Override
    public void unlock() {
        String script =
                "if redis.call('hexists',KEYS[1],ARGV[1]) ==0 then" +
                    "return nil" +
                "elseif redis.call('hincrby',KEYS[1],ARGV[1],-1)==0 then" +
                    "return redis.call('del',KEYS[1])" +
                "else " +
                    "return 0" +
                "end";
        //nil=false 1=true 0=false
        Long flag = redisTemplate.execute(new DefaultRedisScript<>(script, Long.class),
                Arrays.asList(lockName), uuidValue, String.valueOf(expireTime));
        if (null == flag)
        {throw new RuntimeException("this lock doesn't exist");}

    }


    private void resetExpireTime(){
        String script = "if redis.call('HEXISTS',KEYS[1],ARGV[1]) ==1 then" +
                "redis.call('EXPIRE',KEYS[1],ARGV[2])" +
                "else" +
                "return 0" +
                "end";


        new Timer().schedule(new TimerTask() {
            @Override
            public void run() {
                if (redisTemplate.execute(new DefaultRedisScript<>(script,Boolean.class),Arrays.asList(lockName),uuidValue,String.valueOf(expireTime))){
                    resetExpireTime();
                }
            }
        },(this.expireTime*1000)/3);

    }

    @Override
    public Condition newCondition() {
        return null;
    }
}
