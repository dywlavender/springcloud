package com.baidu.cloudjob3_1aggregation.client;

import com.baidu.cloudjob3_1aggregation.entity.Transaction;
import com.baidu.cloudjob3_1aggregation.vo.ResponseVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "transaction-service")
public interface TransactionServiceClient {
    @PostMapping("/api/transactions")
    public ResponseEntity<ResponseVO> insert(@RequestBody Transaction transaction);
}
