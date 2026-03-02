package com.baidu.cloudjob3_2orderflow.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;


@Data
public class Points {
// 交易ID
    private Long id;
    //
    private String name;
    private String userId;
    private BigDecimal point;
}
