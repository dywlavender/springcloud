package com.baidu.cloudjob3_1payment.service;

import com.baidu.cloudjob3_1payment.entity.Payment;
import com.baidu.cloudjob3_1payment.mapper.PaymentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

@Service
public class PaymentService {
    @Resource
    private PaymentMapper transactionMapper;
    @Transactional
    public void insert(Payment payment) {
        transactionMapper.insert(payment);
    } }
