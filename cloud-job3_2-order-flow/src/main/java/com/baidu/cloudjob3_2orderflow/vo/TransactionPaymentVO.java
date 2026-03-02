package com.baidu.cloudjob3_2orderflow.vo;

import com.baidu.cloudjob3_2orderflow.entity.Inventory;
import com.baidu.cloudjob3_2orderflow.entity.Order;
import com.baidu.cloudjob3_2orderflow.entity.Points;
import lombok.Data;

@Data
public class TransactionPaymentVO {
    private Order order;
    private String name;

}
