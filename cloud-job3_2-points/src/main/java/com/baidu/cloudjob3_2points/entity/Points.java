package com.baidu.cloudjob3_2points.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;


@Data
@TableName("points.points")
public class Points {
    @TableId(type = IdType.AUTO)
// 交易ID
    private Integer id;
    //
    private String name;
    private String userId;
    private BigDecimal point;
}
