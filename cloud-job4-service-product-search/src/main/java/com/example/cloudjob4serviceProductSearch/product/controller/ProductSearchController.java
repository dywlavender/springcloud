package com.example.cloudjob4serviceProductSearch.product.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.cloudjob4serviceProductSearch.product.entity.FinancialProduct;
import com.example.cloudjob4serviceProductSearch.product.mapper.FinancialProductMapper;
import com.example.cloudjob4serviceProductSearch.product.service.FinancialProductService;
import com.example.cloudjob4serviceProductSearch.product.vo.ResponseVo;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin("*")
public class ProductSearchController {
    @Resource
    private FinancialProductService productService;

//    turnPageBeginPos=1&turnPageShowNum=6&prdNameOrCode=&
//    offSet=1&currPage=1&prdClassify=1&riskLevel=1&ipoType=0&prdSaleState=0&taCode=66
    @PostMapping("/zhongtai/finance/prds/p-onsale-channel")
    public ResponseVo search(Integer turnPageBeginPos,Integer turnPageShowNum,Integer offSet,Integer currPage,
            String prdNameOrCode ,Integer riskLevel, Integer prdClassify, Integer ipoType, Integer prdSaleState,
                             Integer taCode) {
        if (turnPageBeginPos == null) {
            turnPageBeginPos = 1;
        }
        if (turnPageShowNum == null) {
            turnPageShowNum = 6;
        }
        if (offSet == null) {
            offSet = 1;
        }
        if (currPage == null) {
            currPage = 1;
        }


        FinancialProduct product = new FinancialProduct();
        if (prdNameOrCode != null) {
            product.setPrdCode(prdNameOrCode);
        }
        if (riskLevel != null) {
            product.setRiskLevel(new Byte(String.valueOf(riskLevel)));
        }
        if (prdClassify != null) {
            product.setPrdClassify(new Byte(String.valueOf(prdClassify)));
        }
        if (ipoType != null) {
            product.setIpoType(new Byte(String.valueOf(ipoType)));
        }
        if (prdSaleState != null) {
            product.setTaCode(String.valueOf(taCode));
        }



        IPage<Map> data = productService.selectByConditions(product,currPage,turnPageShowNum);
        HashMap<String, Object> body = new HashMap<>();
        body.put("retNum",data.getSize());
        body.put("turnPageTotalNum",data.getTotal());
        body.put("list",data.getRecords());
        return new ResponseVo(data);
    }



}
