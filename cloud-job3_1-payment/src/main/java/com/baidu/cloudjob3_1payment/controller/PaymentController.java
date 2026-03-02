package com.baidu.cloudjob3_1payment.controller;

import com.baidu.cloudjob3_1payment.entity.Payment;
import com.baidu.cloudjob3_1payment.service.PaymentAction;
import com.baidu.cloudjob3_1payment.service.PaymentService;
import com.baidu.cloudjob3_1payment.vo.ResponseVO;
import io.seata.rm.tcc.api.BusinessActionContext;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
public class PaymentController {
    @Resource
    PaymentService paymentService;
    @Resource
    PaymentAction paymentAction;

    @PostMapping("/api/payments")
    public ResponseEntity<ResponseVO> insert(@RequestBody Payment payment) {
        paymentService.insert(payment);
        return ResponseEntity.ok(new ResponseVO(payment));
    }


//    @PostMapping("/api/payments")
//    public ResponseEntity<ResponseVO> insert(@RequestBody Payment payment) {
//        paymentAction.prepare(new BusinessActionContext(), payment);
//        return ResponseEntity.ok(new ResponseVO(payment));
//
//    }
}
