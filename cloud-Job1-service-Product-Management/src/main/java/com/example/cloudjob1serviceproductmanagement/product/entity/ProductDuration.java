package com.example.cloudjob1serviceproductmanagement.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class ProductDuration {
    @TableId(value = "product_duration_id", type = IdType.AUTO)
    private Integer productDurationId;
    private String productDurationName;
    private Integer seq;

    public Integer getProductDurationId() {
        return productDurationId;
    }

    public void setProductDurationId(Integer productDurationId) {
        this.productDurationId = productDurationId;
    }

    public String getProductDurationName() {
        return productDurationName;
    }

    public void setProductDurationName(String productDurationName) {
        this.productDurationName = productDurationName;
    }

    public Integer getSeq() {
        return seq;
    }

    public void setSeq(Integer seq) {
        this.seq = seq;
    }
}