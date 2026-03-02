package com.example.cloudjob1serviceproductmanagement.product.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.cloudjob1serviceproductmanagement.product.entity.CurrencyType;
import com.example.cloudjob1serviceproductmanagement.product.entity.ProductDuration;
import com.example.cloudjob1serviceproductmanagement.product.entity.ProductType;
import com.example.cloudjob1serviceproductmanagement.product.entity.RiskLevel;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import com.example.cloudjob1serviceproductmanagement.product.mapper.CurrencyTypeMapper;
import com.example.cloudjob1serviceproductmanagement.product.mapper.ProductDurationMapper;
import com.example.cloudjob1serviceproductmanagement.product.mapper.ProductTypeMapper;
import com.example.cloudjob1serviceproductmanagement.product.mapper.RiskLevelMapper;
import com.example.cloudjob1serviceproductmanagement.product.mapper.ProductDataMapper;
import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Service
public class ProductService {
    @Resource
    private CurrencyTypeMapper currencyTypeMapper;
    @Resource
    private ProductDurationMapper productDurationMapper;
    @Resource
    private ProductTypeMapper productTypeMapper;
    @Resource
    private RiskLevelMapper riskLevelMapper;

    @Resource
    private ProductDataMapper productDataMapper;

    public ProductService() {
    }


    /**
     * 根据给定的条件和分页参数查询数据，并返回分页结果集。
     * @param params 查询条件，通常为一个包含过滤条件的Map对象。
     * @param page 当前页码。
     * @param rows 每页显示的记录数。
     * @return 分页查询的结果，每一条记录为Map类型，包含了查询到的数据。

    该注解`@Cacheable`标记的方法`selectByConditions`会在执行前检查缓存。
    如果缓存中存在键为"`productList`"加上页面(`page`)、行数(`rows`)和参数(`params`)拼接而成的字符串的缓存项，
    则直接返回该缓存结果，避免执行实际的数据库查询操作，从而提高效率。
    若缓存中没有对应项，则执行方法查询数据库，并将结果存入缓存，键为拼接后的字符串，以便后续相同请求可以直接使用缓存中的数据。
    */
    @Cacheable(value = "productList",key = "#page+'_'+#rows+'_'+#params")
    public IPage<Map> selectByConditions(Map params, Integer page, Integer rows) {
        IPage p = new Page(page, rows); // 创建分页对象
        return productDataMapper.selectByConditions(p, params); // 调用Mapper方法进行分页查询
    }

    /**
     * 获取所有货币类型的列表，并按照'seq'字段升序排序。
     * @return 排序后的货币类型列表。
     */

    @Cacheable(value = "currencyTypeList")
    public List<CurrencyType> getAllCurrencyTypesSortedBySeq() {
        QueryWrapper<CurrencyType> queryWrapper = new QueryWrapper<>(); // 创建查询包装器
        queryWrapper.orderByAsc("seq"); // 设置排序条件，按'seq'字段升序
        return currencyTypeMapper.selectList(queryWrapper); // 执行查询并返回结果列表
    }

    /**
     * 获取所有产品期限的列表，并按照'seq'字段升序排序。
     * @return 排序后的产品期限列表。
     */
    @Cacheable(value = "productDurationList")
    public List<ProductDuration> getAllProductDurationsSortedBySeq() {
        QueryWrapper<ProductDuration> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("seq");
        return productDurationMapper.selectList(queryWrapper);
    }

    /**
     * 获取所有产品类型的列表，并按照'seq'字段升序排序。
     * @return 排序后的产品类型列表。
     */
    @Cacheable("productTypeList")
    public List<ProductType> getAllProductTypesSortedBySeq() {
        QueryWrapper<ProductType> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("seq");
        return productTypeMapper.selectList(queryWrapper);
    }

    /**
     * 获取所有风险级别的列表，并按照'seq'字段升序排序。
     * @return 排序后的风险级别列表。
     */
    @Cacheable("riskLevelList")
    public List<RiskLevel> getAllRiskLevelsSortedBySeq() {
        QueryWrapper<RiskLevel> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("seq");
        return riskLevelMapper.selectList(queryWrapper);
    }
}
