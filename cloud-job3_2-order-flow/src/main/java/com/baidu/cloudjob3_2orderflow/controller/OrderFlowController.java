package com.baidu.cloudjob3_2orderflow.controller;


import com.baidu.cloudjob3_2orderflow.entity.Inventory;
import com.baidu.cloudjob3_2orderflow.entity.Points;
import com.baidu.cloudjob3_2orderflow.service.AggregationService;
import com.baidu.cloudjob3_2orderflow.vo.ResponseVO;
import com.baidu.cloudjob3_2orderflow.vo.TransactionPaymentVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.math.BigDecimal;

@Slf4j
@RestController
public class OrderFlowController {
    @Resource
    AggregationService aggregationService;
    @PostMapping("/api/orderflow")
    public ResponseEntity<ResponseVO> transactionAndPayment(@RequestBody TransactionPaymentVO transactionPaymentVO){
        try{
//            ResponseEntity<ResponseVO> orderNumBySku = aggregationService.queryOrderNumBySku(transactionPaymentVO.getOrder());

            BigDecimal amount = transactionPaymentVO.getOrder().getAmount();
            Points points = new Points();
            points.setPoint(amount);
            points.setName(transactionPaymentVO.getName());
            points.setUserId(transactionPaymentVO.getOrder().getUserId());
            Inventory inventory = new Inventory();
            inventory.setSku(transactionPaymentVO.getOrder().getSku());
            inventory.setNum(transactionPaymentVO.getOrder().getNum());
            aggregationService.transactionAndPayment(transactionPaymentVO.
                    getOrder(), inventory,points);
            return new ResponseEntity<>(new ResponseVO(), HttpStatus.OK);
        }catch (Exception e){
            log.error("异常",e);
            return new ResponseEntity<>(new ResponseVO("500",e.getMessage( ),null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    } }
