package com.baidu.cloudjob3_1aggregation.service;

import com.baidu.cloudjob3_1aggregation.client.PaymentServiceClient;
import com.baidu.cloudjob3_1aggregation.client.TransactionServiceClient;
import com.baidu.cloudjob3_1aggregation.entity.Payment;
import com.baidu.cloudjob3_1aggregation.entity.Transaction;
//import io.seata.spring.annotation.GlobalTransactional;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class AggregationService {
    @Resource
    PaymentServiceClient paymentServiceClient;
    @Resource
    TransactionServiceClient transactionServiceClient;
    /**
     * 在全局事务中处理交易和⽀付的插⼊操作。
     * 使⽤Seata的全局事务注解@GlobalTransactional，确保交易和⽀付操作的原⼦性。
     *
     * @param transaction 交易信息，待插⼊到交易服务。
     * @param payment ⽀付信息，待插⼊到⽀付服务。
     */
//    @GlobalTransactional(name = "my_test_tx_group", timeoutMills = 300000)
    public void transactionAndPayment(Transaction transaction, Payment payment) {
        transactionServiceClient.insert(transaction);
        paymentServiceClient.insert(payment);
    } }
