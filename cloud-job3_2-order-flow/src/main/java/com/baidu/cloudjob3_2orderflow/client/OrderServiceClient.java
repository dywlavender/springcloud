package com.baidu.cloudjob3_2orderflow.client;


import com.baidu.cloudjob3_2orderflow.entity.Order;
import com.baidu.cloudjob3_2orderflow.vo.ResponseVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "order-service")
public interface OrderServiceClient {
    @PostMapping("/api/order/insert")
    public ResponseEntity<ResponseVO> insert(@RequestBody Order order) ;

    @PostMapping("/api/order/queryNumBySku")
    public ResponseEntity<ResponseVO> queryNumBySku(@RequestBody Order order) ;
}
