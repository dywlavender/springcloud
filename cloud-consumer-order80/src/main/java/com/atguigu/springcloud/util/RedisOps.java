package com.atguigu.springcloud.util;

import org.springframework.util.StringUtils;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.params.ScanParams;
import redis.clients.jedis.resps.ScanResult;
import redis.clients.jedis.resps.Tuple;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class RedisOps {
    public void delBigHash(String host,int port,String password,String bigHashKey){
        try (Jedis jedis = new Jedis(host, port)) {
            if (!StringUtils.isEmpty(password)) {
                jedis.auth(password);
            }
            ScanParams scanParams = new ScanParams().count(100);
            String cursor = "0";
            do {
                ScanResult<Map.Entry<String, String>> hscan = jedis.hscan(bigHashKey, cursor, scanParams);
                List<Map.Entry<String, String>> result = hscan.getResult();
                if (result != null && !result.isEmpty()) {
                    for (Map.Entry<String, String> entry : result) {
                        jedis.hdel(bigHashKey, entry.getValue());
                    }
                }
                cursor = hscan.getCursor();
            } while (!"0".equals(cursor));
            jedis.del(bigHashKey);
        }
    }



    public void delBigList(String host,int port, String password,String bigListKey){
        try (Jedis jedis = new Jedis(host, port)) {
            if (!StringUtils.isEmpty(port)) {
                jedis.auth(password);
            }
            long llen = jedis.llen(bigListKey);
            int counter = 0;
            int left = 100;
            while (counter < llen) {
                jedis.ltrim(bigListKey, left, llen);
                counter += left;
            }
            jedis.del(bigListKey);
        }

    }


    public void delBigSet(String host,int port,String password,String bigHashKey){
        try (Jedis jedis = new Jedis(host, port)) {
            if (!StringUtils.isEmpty(password)) {
                jedis.auth(password);
            }
            ScanParams scanParams = new ScanParams().count(100);
            String cursor = "0";
            do {
                ScanResult<String> hscan = jedis.sscan(bigHashKey, cursor, scanParams);
                List<String> result = hscan.getResult();
                if (result != null && !result.isEmpty()) {
                    for (String entry : result) {
                        jedis.srem(bigHashKey, entry);
                    }
                }
                cursor = hscan.getCursor();
            } while (!"0".equals(cursor));
            jedis.del(bigHashKey);
        }
    }

    public void delBigZSet(String host,int port,String password,String bigHashKey){
        try (Jedis jedis = new Jedis(host, port)) {
            if (!StringUtils.isEmpty(password)) {
                jedis.auth(password);
            }
            ScanParams scanParams = new ScanParams().count(100);
            String cursor = "0";
            do {
                ScanResult<Tuple> hscan = jedis.zscan(bigHashKey, cursor, scanParams);
                List<Tuple> result = hscan.getResult();
                if (result != null && !result.isEmpty()) {
                    for (Tuple entry : result) {
                        jedis.zrem(bigHashKey, entry.getElement());
                    }
                }
                cursor = hscan.getCursor();
            } while (!"0".equals(cursor));
            jedis.del(bigHashKey);
        }
    }

    public static void main(String[] args) {
        BigDecimal bigDecimal = new BigDecimal("0.000464");
        System.out.println(bigDecimal.toString());
    }

}
