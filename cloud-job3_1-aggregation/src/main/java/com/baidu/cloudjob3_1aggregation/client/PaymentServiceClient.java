package com.baidu.cloudjob3_1aggregation.client;

import com.baidu.cloudjob3_1aggregation.entity.Payment;
import com.baidu.cloudjob3_1aggregation.vo.ResponseVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "payment-service")
public interface PaymentServiceClient {
    @PostMapping("/api/payments")
    public ResponseEntity<ResponseVO> insert(@RequestBody Payment payment) ;
}
