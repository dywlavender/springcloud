package com.baidu.cloudjob3_1aggregation.entity;

import lombok.Data;

@Data
public class Payment {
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
