package com.example.cloudjob4serviceProductSearch.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.cloudjob4serviceProductSearch.product.entity.FinancialProduct;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

@Mapper
public interface FinancialProductMapper extends BaseMapper<FinancialProduct> {
    public IPage<Map> selectByConditions(IPage page , @Param("params") FinancialProduct params);
}
