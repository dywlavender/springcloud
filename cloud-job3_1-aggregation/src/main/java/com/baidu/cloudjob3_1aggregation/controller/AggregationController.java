package com.baidu.cloudjob3_1aggregation.controller;

import com.baidu.cloudjob3_1aggregation.service.AggregationService;
import com.baidu.cloudjob3_1aggregation.vo.ResponseVO;
import com.baidu.cloudjob3_1aggregation.vo.TransactionPaymentVO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
public class AggregationController {
    @Resource
    AggregationService aggregationService;
    @PostMapping("/api/aggregation")
    public ResponseEntity<ResponseVO> transactionAndPayment(@RequestBody TransactionPaymentVO transactionPaymentVO){
        try{
            aggregationService.transactionAndPayment(transactionPaymentVO.
                    getTransaction(), transactionPaymentVO.getPayment());
            return new ResponseEntity<>(new ResponseVO(), HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(new ResponseVO("500",e.getMessage( ),null), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    } }
