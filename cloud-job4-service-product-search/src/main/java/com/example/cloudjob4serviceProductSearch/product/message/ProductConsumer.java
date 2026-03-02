package com.example.cloudjob4serviceProductSearch.product.message;

import com.example.cloudjob4serviceProductSearch.product.entity.FinancialProduct;
import com.example.cloudjob4serviceProductSearch.product.mapper.FinancialProductMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.Set;


@RocketMQMessageListener(topic = "product-topic",consumerGroup = "${rocketmq.consumer.group}",
selectorExpression = "*")
@Slf4j
@Component
public class ProductConsumer implements RocketMQListener<MessageExt> {
    @Resource
    private FinancialProductMapper productDataMapper;

    @Resource
    private RedisTemplate redisTemplate;

    @Override
    @Transactional
    public void onMessage(MessageExt messageExt) {
        String op = messageExt.getProperties().get("op");
        String json = new String(messageExt.getBody(), StandardCharsets.UTF_8);
        log.info("message: "+ json);
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            FinancialProduct productData = objectMapper.readValue(json, FinancialProduct.class);
            switch (op){
                case "insert":
                    productDataMapper.insert(productData);
                    log.info("插入数据:{}",productData);
                    break;
                case "update":
                    productDataMapper.updateById(productData);
                    log.info("同步更新数据:{}",productData);
                    break;
                case "delete":
                    productDataMapper.deleteById(productData.getId());
                    log.info("同步删除数据:{}",productData);
                    break;
                default:
                    log.warn("未知操作类型：{}", op);

            }
            clearCache();

        } catch (Exception e) {
            log.error("json类型转换异常",e);
            throw new RuntimeException("消息处理失败",e);
        }



    }

    public  void clearCache(){
        Set keys = redisTemplate.keys("productList*");
        if (!keys.isEmpty()){
            redisTemplate.delete(keys);
        }

    }
}
