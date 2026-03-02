package com.baidu.cloudjob3_1payment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("payment")
public class Payment {
    @TableId(type = IdType.AUTO)
    // ⽀付ID
    private Integer paymentId;

    // ⽀付⾦额
    private Double paymentAmount;

    // ⽀付⽇期
    private String paymentDate;

    // ⽀付渠道
    private String paymentChannel;

    // 状态
    private String status;

    // 创建时间
    private String createTime;

    // 更新时间
    private String updateTime;

    // 事务状态
    private Integer txState; }
