package com.baidu.cloudjob3_2orderflow.client;


import com.baidu.cloudjob3_2orderflow.entity.Inventory;
import com.baidu.cloudjob3_2orderflow.vo.ResponseVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "inventory-service")
public interface InventoryServiceClient {

    @PostMapping("/api/inventory/update")
    public ResponseEntity<ResponseVO> update(@RequestBody Inventory inventory) ;
}
