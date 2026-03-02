package com.example.cloudjob4serviceproductmanagement.product.service;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.cloudjob4serviceproductmanagement.product.entity.FinancialProduct;
import com.example.cloudjob4serviceproductmanagement.product.mapper.FinancialProductMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class FinancialProductDataService {


    @Autowired
    private FinancialProductMapper FinancialProductMapper;

    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    @Transactional(rollbackFor = Exception.class)
    public void insert(FinancialProduct financialProduct){
        QueryWrapper<FinancialProduct> FinancialProductQueryWrapper = new QueryWrapper<>();
        FinancialProductQueryWrapper.eq("prd_code",
                financialProduct.getPrdCode());

        if (FinancialProductMapper.selectOne(FinancialProductQueryWrapper) != null){
            throw new IllegalStateException();
        }
        FinancialProductMapper.insert(financialProduct);
        publishMessage("insert",financialProduct);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateById(FinancialProduct financialProduct){
        QueryWrapper<FinancialProduct> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("prd_code",financialProduct.getPrdCode())
                .notIn("id",financialProduct.getId());
        List<FinancialProduct> dataList = FinancialProductMapper.selectList(queryWrapper);
        if (!dataList.isEmpty()){
            throw new IllegalStateException(financialProduct.getPrdCode()+"产品编码已存在");
        }else {
            FinancialProductMapper.updateById(financialProduct);
            publishMessage("update",financialProduct);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public FinancialProduct deleteById(Integer id){
        FinancialProduct FinancialProduct = FinancialProductMapper.selectById(id);
        if (FinancialProduct == null){
            throw new IllegalStateException(id + "产品不存在");
        }

        FinancialProductMapper.deleteById(id);
        publishMessage("delete",FinancialProduct);
        return FinancialProduct;
    }

    public void publishMessage(String op, FinancialProduct financialProduct){
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("op", op);
        rocketMQTemplate.convertAndSend("product-topic",financialProduct,  map);
//        log.info("发送MQ，操作："+op+"，消息内容："+JSON.toJSONString(financialProduct));
//        log.info("发送MQ，操作："+op+"，消息内容："+JSON.toJSONString(map));
    }



}
