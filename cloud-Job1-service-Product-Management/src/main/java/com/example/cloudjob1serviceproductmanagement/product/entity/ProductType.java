package com.example.cloudjob1serviceproductmanagement.product.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName("product_type")
@Data
public class ProductType {
    private Integer productTypeId;
    private String productTypeName;
    private Integer seq;
    // Getters and setters (omitted for brevity)

    public Integer getProductTypeId() {
        return productTypeId;
    }

    public void setProductTypeId(Integer productTypeId) {
        this.productTypeId = productTypeId;
    }

    public String getProductTypeName() {
        return productTypeName;
    }

    public void setProductTypeName(String productTypeName) {
        this.productTypeName = productTypeName;
    }

    public Integer getSeq() {
        return seq;
    }

    public void setSeq(Integer seq) {
        this.seq = seq;
    }
}
