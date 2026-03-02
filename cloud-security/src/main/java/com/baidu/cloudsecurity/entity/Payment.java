package com.baidu.cloudsecurity.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.ToString;

@Data
@TableName("payment")
@ToString
public class Payment {
    @TableId(type = IdType.AUTO)
    // ⽀付ID
    private Integer paymentId;

    // ⽀付⾦额
    private Double paymentAmount;

    // ⽀付⽇期
    private String paymentDate;

    private String loanAmt;



    }

