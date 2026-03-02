package com.baidu.cloudjob3_2order.controller;

import com.baidu.cloudjob3_2order.entity.Order;
import com.baidu.cloudjob3_2order.service.OrderService;
import com.baidu.cloudjob3_2order.vo.ResponseVO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;


@RestController
public class OrderController {
    @Resource
    OrderService orderService;



    @PostMapping("/api/order/insert")
    public ResponseEntity<ResponseVO> insert(@RequestBody Order order) {
        orderService.insert(order);
        return ResponseEntity.ok(new ResponseVO(order));
    }
    @PostMapping("/api/order/queryNumBySku")
    public ResponseEntity<ResponseVO> queryNumBySku(@RequestBody Order order) {
        Long orderNumBySku = orderService.getOrderNumBySku(order);
        return ResponseEntity.ok(new ResponseVO(orderNumBySku));
    }

}
