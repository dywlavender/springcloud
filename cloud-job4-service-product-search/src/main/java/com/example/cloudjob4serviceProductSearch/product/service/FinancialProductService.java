package com.example.cloudjob4serviceProductSearch.product.service;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.cloudjob4serviceProductSearch.product.entity.FinancialProduct;
import com.example.cloudjob4serviceProductSearch.product.mapper.FinancialProductMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

@Slf4j
@Service
public class FinancialProductService {


    @Autowired
    private FinancialProductMapper productMapper;

    @Autowired
    private RocketMQTemplate rocketMQTemplate;

        /*
     该注解`@Cacheable`标记的⽅法`selectByConditions`会在执⾏前检查缓存。
     如果缓存中存在键为"`productList`"加上⻚⾯(`page`)、⾏数(`rows`)和参数(`param
    s`)拼接⽽成的字符串的缓存项，
     则直接返回该缓存结果，避免执⾏实际的数据库查询操作，从⽽提⾼效率。
     若缓存中没有对应项，则执⾏⽅法查询数据库，并将结果存⼊缓存，键为拼接后的字符串，以便
    后续相同请求可以直接使⽤缓存中的数据。
     */
    @Cacheable(value = "productList",key = "#page+'_'+#rows+'_'+#params")
    public IPage<Map> selectByConditions(FinancialProduct params, Integer page , Integer
            rows){
        log.info("查询数据库，查询条件："+ JSON.toJSONString(params));
        IPage p = new Page(page, rows);
        return productMapper.selectByConditions(p,params);
    }

    public static void main(String[] args) throws ExecutionException, InterruptedException, TimeoutException {
        ThreadPoolExecutor executor = new ThreadPoolExecutor(2, 2, 100, TimeUnit.SECONDS, new ArrayBlockingQueue<>(1));
        CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
            System.out.println("start async----");
            try {
                Thread.sleep(10000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            System.out.println("end async----");
            return "success";
        }, executor);
        String s = future.get(3, TimeUnit.SECONDS);
        future.whenComplete((result,ex)->{
            if (ex != null){
                System.out.println(ex.getMessage());
            }else {
                System.out.println(result);
            }
        });

    }


}

