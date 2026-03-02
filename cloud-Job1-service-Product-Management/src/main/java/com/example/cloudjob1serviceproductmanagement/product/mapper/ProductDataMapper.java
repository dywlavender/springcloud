package com.example.cloudjob1serviceproductmanagement.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.cloudjob1serviceproductmanagement.product.entity.ProductData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

@Mapper
public interface ProductDataMapper extends BaseMapper<ProductData> {
    public IPage<Map> selectByConditions(IPage page , @Param("params") Map params);
}
