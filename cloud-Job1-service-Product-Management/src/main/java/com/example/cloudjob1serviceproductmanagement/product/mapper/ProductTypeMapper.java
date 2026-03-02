package com.example.cloudjob1serviceproductmanagement.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.cloudjob1serviceproductmanagement.product.entity.ProductType;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductTypeMapper extends BaseMapper<ProductType> {
    // You can add custom query methods here if needed
}
