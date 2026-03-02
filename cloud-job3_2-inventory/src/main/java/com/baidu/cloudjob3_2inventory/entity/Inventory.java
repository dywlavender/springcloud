package com.baidu.cloudjob3_2inventory.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("inventory.inventory")
public class Inventory {
    @TableId(type = IdType.AUTO)
    private Integer id;
    //
    private String sku;
    private Integer num;
}
