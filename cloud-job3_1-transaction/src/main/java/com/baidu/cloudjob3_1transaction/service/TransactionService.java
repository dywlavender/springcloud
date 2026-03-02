package com.baidu.cloudjob3_1transaction.service;

import com.baidu.cloudjob3_1transaction.entity.Transaction;
import com.baidu.cloudjob3_1transaction.mapper.TransactionMapper;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

@Service
public class TransactionService {
    @Resource
    private TransactionMapper transactionMapper;
    @Transactional
    public void insert(Transaction transaction) {
        transactionMapper.insert(transaction);
    }
}
