package com.baidu.cloudjob3_2orderflow.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class Inventory {
    private Integer id;
    //
    private String sku;
    private Integer num;
}
