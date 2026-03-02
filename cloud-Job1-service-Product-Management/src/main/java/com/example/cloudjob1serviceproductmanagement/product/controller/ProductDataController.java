package com.example.cloudjob1serviceproductmanagement.product.controller;


import com.example.cloudjob1serviceproductmanagement.product.entity.ProductData;
import com.example.cloudjob1serviceproductmanagement.product.service.ProductDataService;
import com.example.cloudjob1serviceproductmanagement.product.vo.ResponseVo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/products")
public class ProductDataController {

    @Resource
    private ProductDataService productDataService;

    @PostMapping("")
    public ResponseEntity<ResponseVo> insert(@RequestBody ProductData productData) {
        try {
            productDataService.insert(productData);
            return new ResponseEntity<>(new ResponseVo(productData), HttpStatus.OK);
        } catch (Exception e) {
            return errorResponse(e.getMessage());
        }
    }

    @PostMapping("/{id}")
    public ResponseEntity<ResponseVo> update(@PathVariable("id") Integer id, @RequestBody ProductData productData) {
        productData.setId(id);

        try{
            productDataService.updateById(productData);
            return new ResponseEntity<>(new ResponseVo(productData), HttpStatus.OK);
        }catch (Exception e){
            return errorResponse(e.getMessage());
        }

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseVo> delete(@PathVariable("id") Integer id) {
        try {
            ProductData productData = productDataService.deleteById(id);
            return new ResponseEntity<>(new ResponseVo(productData), HttpStatus.OK);

        } catch (Exception e) {
            return errorResponse(e.getMessage());
        }
    }
    public ResponseEntity<ResponseVo> errorResponse(String message) {
        return new ResponseEntity<>(new ResponseVo("500",message,null), HttpStatus.INTERNAL_SERVER_ERROR);
    }
    }
