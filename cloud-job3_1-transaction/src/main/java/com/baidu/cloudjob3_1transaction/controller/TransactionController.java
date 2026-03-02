package com.baidu.cloudjob3_1transaction.controller;

import com.baidu.cloudjob3_1transaction.entity.Transaction;
import com.baidu.cloudjob3_1transaction.service.TransactionAction;
import com.baidu.cloudjob3_1transaction.service.TransactionService;
import com.baidu.cloudjob3_1transaction.vo.ResponseVO;

import io.seata.rm.tcc.api.BusinessActionContext;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
public class TransactionController {
    @Resource
    TransactionService transactionService;

    @Resource
    TransactionAction transactionAction;

    @PostMapping("/api/transactions")
    public ResponseEntity<ResponseVO> insert(@RequestBody Transaction transaction) {
        transactionService.insert(transaction);
        return ResponseEntity.ok(new ResponseVO(transaction));
    }
//@PostMapping("/api/transactions")
//public ResponseEntity<ResponseVO> insert(@RequestBody Transaction transaction){
//    transactionAction.prepare(new BusinessActionContext(),transaction) ;
//    return ResponseEntity.ok(new ResponseVO(transaction));
//}
}
