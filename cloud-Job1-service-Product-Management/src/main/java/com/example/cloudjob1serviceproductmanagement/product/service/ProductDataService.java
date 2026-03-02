package com.example.cloudjob1serviceproductmanagement.product.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.cloudjob1serviceproductmanagement.product.entity.ProductData;
import com.example.cloudjob1serviceproductmanagement.product.mapper.ProductDataMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductDataService {


    @Autowired
    private ProductDataMapper productDataMapper;

    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    @Transactional(rollbackFor = Exception.class)
    public void insert(ProductData productData){
        QueryWrapper<ProductData> productDataQueryWrapper = new QueryWrapper<>();
        productDataQueryWrapper.eq("product_code",
                productData.getProductCode());

        if (productDataMapper.selectOne(productDataQueryWrapper) != null){
            throw new IllegalStateException();
        }
        productDataMapper.insert(productData);
        publishMessage("insert",productData);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateById(ProductData productData){
        QueryWrapper<ProductData> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("product_code",productData.getProductCode())
                .notIn("id",productData.getId());
        List<ProductData> dataList = productDataMapper.selectList(queryWrapper);
        if (!dataList.isEmpty()){
            throw new IllegalStateException(productData.getProductCode()+"产品编码已存在");
        }else {
            productDataMapper.updateById(productData);
            publishMessage("update",productData);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductData deleteById(Integer id){
        ProductData productData = productDataMapper.selectById(id);
        if (productData == null){
            throw new IllegalStateException(id + "产品不存在");
        }

        productDataMapper.deleteById(id);
        publishMessage("delete",productData);
        return productData;
    }

    public void publishMessage(String op, ProductData productData){
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("op", op);
        rocketMQTemplate.convertAndSend("product-topic",productData,  map);
    }

    public static void main(String[] args) {
        String str = "1,2,3,";
        String[] split = str.split(",",0);
        System.out.println(Arrays.toString(Arrays.stream(split).toArray()));
    }

}
