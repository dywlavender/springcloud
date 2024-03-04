package com.atguigu.springcloud.controller;

import com.google.common.util.concurrent.RateLimiter;
import com.netflix.ribbon.proxy.annotation.Var;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.PostConstruct;

@RestController
public class RateLimiterController {
    RateLimiter rateLimiter = RateLimiter.create(1.0);

    @PostMapping("/ratelimiter")
    public String testRateLimiter(){
        if (rateLimiter.tryAcquire()){
            return "success";
        }
        return "fail";
    }

}
