package com.baidu.cloudjob3_2order.service;


import com.baidu.cloudjob3_2order.entity.Order;
import com.baidu.cloudjob3_2order.mapper.OrderMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;


@Service
public class OrderService {
    @Resource
    private OrderMapper orderMapper;
    @Transactional
    public void insert(Order order) {
        orderMapper.insert(order);
    }

    @Transactional
    public void update(Order order) {
        UpdateWrapper<Order> wrapper = new UpdateWrapper<>();
        wrapper.eq("sku", order.getSku());
        wrapper.set("num", order.getNum());
        orderMapper.update(order,wrapper);
    }

    public Long getOrderNumBySku(Order order) {
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("sku",order.getSku());
        return orderMapper.selectCount(queryWrapper);
    }
}
