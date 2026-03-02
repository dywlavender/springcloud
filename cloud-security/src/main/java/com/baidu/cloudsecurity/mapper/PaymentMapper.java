package com.baidu.cloudsecurity.mapper;

//import com.baidu.cloudjob3_1payment.entity.Payment;
import com.baidu.cloudsecurity.entity.Payment;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

public interface PaymentMapper extends BaseMapper<Payment> {
    Payment selectByIdMap1();
    Payment selectByIdMap2();
    Payment selectByIdMap3();
    Payment selectByIdMap4();
    List<Payment> selectByIdMap6();

}