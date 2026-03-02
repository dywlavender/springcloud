package com.baidu.cloudjob3_2order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;


@Data
@TableName("order.order")
public class Order {
    @TableId(type = IdType.AUTO)
    private Integer id;
    //
    private String sku;
    private String userId;
    private Integer num;
    private BigDecimal amount;
}
