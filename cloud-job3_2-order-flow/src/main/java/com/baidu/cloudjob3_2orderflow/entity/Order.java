package com.baidu.cloudjob3_2orderflow.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;


@Data
public class Order {
    private Integer id;
    //
    private String sku;
    private String userId;
    private Integer num;
    private BigDecimal amount;
}

