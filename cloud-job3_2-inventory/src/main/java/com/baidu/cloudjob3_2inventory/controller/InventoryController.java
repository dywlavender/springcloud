package com.baidu.cloudjob3_2inventory.controller;

import com.baidu.cloudjob3_2inventory.entity.Inventory;
import com.baidu.cloudjob3_2inventory.service.InventoryService;
import com.baidu.cloudjob3_2inventory.vo.ResponseVO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;


@RestController
public class InventoryController {
    @Resource
    InventoryService inventoryService;



    @PostMapping("/api/inventory/update")
    public ResponseEntity<ResponseVO> update(@RequestBody Inventory inventory) {

        Integer count = inventoryService.queryCount(inventory) - inventory.getNum();

        if (count < 0){
            throw new IllegalStateException(inventory.getSku()+"数量不足");
        }
        inventory.setNum( count);
        inventoryService.update(inventory);
        return ResponseEntity.ok(new ResponseVO(inventory));
    }

    @PostMapping("/api/inventory/insert")
    public ResponseEntity<ResponseVO> insert(@RequestBody Inventory inventory) {
        inventoryService.insert(inventory);
        return ResponseEntity.ok(new ResponseVO(inventory));
    }

    @PostMapping("/api/inventory/queryCount")
    public ResponseEntity<ResponseVO> queryCount(@RequestBody Inventory inventory) {
        Integer count = inventoryService.queryCount(inventory);
        return ResponseEntity.ok(new ResponseVO(count));
    }

}
