package com.example.cloudjob1serviceproductmanagement.product.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.cloudjob1serviceproductmanagement.product.service.ProductService;
import com.example.cloudjob1serviceproductmanagement.product.vo.ResponseVo;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin("*")
public class ProductController {
    @Resource
    private ProductService productService;


    @GetMapping("/search")
    public ResponseVo search(Integer productId , Integer productTypeId, Integer productDurationId,
                             Integer riskLevelId, Integer currencyTypeId, Integer page, Integer rows) {
        if (page == null) {
            page = 1;
        }
        if (rows == null) {
            rows = 50;
        }

        Map params = new HashMap();

        if (productId != null && productId != 0) {
            params.put("productId", productId);
        }else{
            params.put("productId", 0);
        }


        if (productTypeId != null && productTypeId != 0) {
            params.put("productTypeId", productTypeId);
        }else{
            params.put("productTypeId", 0);
        }

        if (productTypeId != null && productTypeId != 0) {
            params.put("productTypeId", productTypeId);
        }else{
            params.put("productTypeId", 0);
        }
        if (productDurationId != null && productDurationId != 0) {
            params.put("productDurationId", productDurationId);
        }else{
            params.put("productDurationId", 0);
        }
        if (riskLevelId != null && riskLevelId != 0) {
            params.put("riskLevelId", riskLevelId);
        }else{
            params.put("riskLevelId", 0);
        }
        if (currencyTypeId != null && currencyTypeId != 0) {
            params.put("currencyTypeId", currencyTypeId);
        }else{
            params.put("currencyTypeId", 0);
        }
        IPage<Map> data = productService.selectByConditions(params, page, rows);
        return new ResponseVo(data);
    }

    @GetMapping("/select_by_id")
    public ResponseVo selectById(Integer productId) {
        ResponseVo responseVo = this.search(productId, null, null, null, null, null, null);
        return responseVo;
    }


    @GetMapping("/product_types")
    public ResponseVo getProductTypes() {
        return new ResponseVo(productService.getAllProductTypesSortedBySeq());
    }

    @GetMapping("/product_durations")
    public ResponseVo getProductDurations() {
        return new ResponseVo(productService.getAllProductDurationsSortedBySeq());
    }

    @GetMapping("/risk_levels")
    public ResponseVo getRiskLevels() {
        return new ResponseVo(productService.getAllRiskLevelsSortedBySeq());
    }

    @GetMapping("/currency_types")
    public ResponseVo getCurrencyTypes() {
        return new ResponseVo(productService.getAllCurrencyTypesSortedBySeq());
    }


}
