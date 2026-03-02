package com.atguigu.springcloud.controller;

import cn.hutool.http.HttpStatus;
import cn.hutool.http.server.HttpServerRequest;
import com.atguigu.springcloud.entities.CommonResult;
import com.atguigu.springcloud.entities.Payment;
import com.atguigu.springcloud.lb.LoadBalancer;
import io.lettuce.core.RedisClient;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RedissonClient;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.async.DeferredResult;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.zip.ZipInputStream;

/**
 * @author dyw
 * @date 2022-03-02  14:22
 */
@RestController
@Slf4j
public class OrderController {
    public static final String PAYMENT_URL = "http://CLOUD-PAYMENT-SERVICE";
    @Resource
    private RestTemplate restTemplate;
    @Resource
    private LoadBalancer loadBalancer;
    @Resource
    public DiscoveryClient discoveryClient;


    @Resource
    public RedisTemplate redisTemplate;

    @Resource
    public RedissonClient redissonClient;


    @PostMapping("/consumer/payment/create")
    public CommonResult<Payment> create(com.atguigu.springcloud.entities.Payment payment){

        return restTemplate.postForObject(PAYMENT_URL+"/payment/create",payment,CommonResult.class);
    }
    @GetMapping("/consumer/payment/get/{id}")
    public CommonResult<Payment> getPayment(@PathVariable("id") Long id){
        return restTemplate.getForObject(PAYMENT_URL+"/payment/get/"+id,CommonResult.class);
    }
    @GetMapping(value = "/consumer/payment/lb")
    public String getPaymentLB(){
        List<ServiceInstance> serviceInstanceList  = discoveryClient.getInstances("CLOUD-PAYMENT-SERVICE");
        if(serviceInstanceList == null || serviceInstanceList.size() <= 0){
            return null;
        }
        ServiceInstance serviceInstance = loadBalancer.instance(serviceInstanceList);
        URI uri = serviceInstance.getUri();
        return restTemplate.getForObject(uri+"/payment/lb",String.class);
    }

    @GetMapping(value = "/test/name/{name}")
    public String getName(@PathVariable("name") String name){
        return name;
    }
    @GetMapping(value = "/**")
    public String getName(HttpServletRequest request){
        return request.getRequestURI();
    }


    @PostMapping(value = "/test/post/header")
    public String getPostHeader(HttpServletRequest request){
        String transCode = request.getHeader("transCode");
        return new Date().toString() +" transCode: "+ transCode +" productCode: "+
                request.getHeader("productCode");
    }

    @PostMapping(value = "/test/deferredResult")
    public DeferredResult<String> getDeferredResult(HttpServletRequest request){
        DeferredResult<String> deferredResult = new DeferredResult<>(10000L, HttpStatus.HTTP_BAD_GATEWAY);
        deferredResult.onTimeout(() ->{
            log.info("调用超时");
        });
        deferredResult.onError(new Consumer<Throwable>() {
            @Override
            public void accept(Throwable throwable) {
                log.info("调用异常");
            }
        });
        deferredResult.onCompletion(()->{
            log.info("调用完成");
        });

        new Thread(()->{
            try {
                TimeUnit.SECONDS.sleep(15);
                deferredResult.setResult("正常处理");
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }).start();
        return deferredResult;
    }


    @GetMapping(value = "/test/redis/{value}")
    public String getValue(@PathVariable("value") String value){
        redisTemplate.opsForValue().set("111",value,60);
        ZipInputStream zipInputStream = new ZipInputStream(new InputStream() {
            @Override
            public int read() throws IOException {
                return 0;
            }
        });
        return value;
    }


    public static void main(String[] args) {
//        BigDecimal bigDecimal = new BigDecimal(10).divide(new BigDecimal(3)).setScale(2, RoundingMode.HALF_UP);
//        System.out.println(bigDecimal.toPlainString());
//
//        BigDecimal divide = new BigDecimal(10).divide(new BigDecimal(3), 2, RoundingMode.HALF_UP);
//        System.out.println(divide.toPlainString());
        BigDecimal bigDecimal1 = new BigDecimal("0");
        int i = BigDecimal.ZERO.compareTo(bigDecimal1);
        System.out.println(i);
    }
}
