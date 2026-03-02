package com.example.cloudjob4serviceproductmanagement.product.controller;


import com.example.cloudjob4serviceproductmanagement.product.entity.FinancialProduct;
import com.example.cloudjob4serviceproductmanagement.product.service.FinancialProductDataService;
import com.example.cloudjob4serviceproductmanagement.product.vo.ResponseVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/products")
public class FinacialProductDataController {

    @Autowired
    private FinancialProductDataService financialProductService;

    @PostMapping("")
    public ResponseEntity<ResponseVo> insert(@RequestBody FinancialProduct productData) {
        try {
            financialProductService.insert(productData);
            return new ResponseEntity<>(new ResponseVo(productData), HttpStatus.OK);
        } catch (Exception e) {
            return errorResponse(e.getMessage());
        }
    }

    @PostMapping("/{id}")
    public ResponseEntity<ResponseVo> update(@PathVariable("id") Integer id, @RequestBody FinancialProduct productData) {
        productData.setId(id);

        try{
            financialProductService.updateById(productData);
            return new ResponseEntity<>(new ResponseVo(productData), HttpStatus.OK);
        }catch (Exception e){
            return errorResponse(e.getMessage());
        }

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseVo> delete(@PathVariable("id") Integer id) {
        try {
            FinancialProduct productData = financialProductService.deleteById(id);
            return new ResponseEntity<>(new ResponseVo(productData), HttpStatus.OK);

        } catch (Exception e) {
            return errorResponse(e.getMessage());
        }
    }
    public ResponseEntity<ResponseVo> errorResponse(String message) {
        return new ResponseEntity<>(new ResponseVo("500",message,null), HttpStatus.INTERNAL_SERVER_ERROR);
    }
    }
