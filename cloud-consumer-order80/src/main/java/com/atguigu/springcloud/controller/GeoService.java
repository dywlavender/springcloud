package com.atguigu.springcloud.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.geo.*;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.stereotype.Service;
import org.springframework.data.redis.core.RedisTemplate;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;

@Service
@Slf4j
public class GeoService {
    public static final String CITY = "city";

    @Resource
    private RedisTemplate redisTemplate;

    public String geoAdd(){
        HashMap<String, Point> hashMap = new HashMap<>();
        hashMap.put("天安门",new Point(116.4,39.9));
        redisTemplate.opsForGeo().add(CITY,hashMap);
        return hashMap.toString();
    }

    public Point position(String member){
        List<Point> position = redisTemplate.opsForGeo().position(CITY, member);
        return position.get(0);
    }

    public String hash(String member){
        List<String> hash = redisTemplate.opsForGeo().hash(CITY, member);
        return hash.get(0);
    }

    public Distance distance(String member1,String member2){
        Distance distance = redisTemplate.opsForGeo().distance(CITY, member1, member2, RedisGeoCommands.DistanceUnit.KILOMETERS);
        return distance;
    }

    public GeoResults<RedisGeoCommands.GeoLocation<String>> radiusBxy(){
        Circle circle = new Circle(116.4, 39.9, Metrics.KILOMETERS.getMultiplier());
        RedisGeoCommands.GeoRadiusCommandArgs limit = RedisGeoCommands.GeoRadiusCommandArgs.newGeoRadiusArgs().includeDistance().includeCoordinates().sortAscending().limit(50);
        GeoResults<RedisGeoCommands.GeoLocation<String>> radius = this.redisTemplate.opsForGeo().radius(CITY, circle, limit);
        return radius;
    }


}
