package com.baidu.cloudjob3_1aggregation.vo;

import com.baidu.cloudjob3_1aggregation.entity.Payment;
import com.baidu.cloudjob3_1aggregation.entity.Transaction;
import lombok.Data;

@Data
public class TransactionPaymentVO {
    private Payment payment;
    private Transaction transaction; }
