package com.baidu.cloudjob3_1payment.service;

import com.alibaba.fastjson.JSONObject;
import com.baidu.cloudjob3_1payment.entity.Payment;
import com.baidu.cloudjob3_1payment.mapper.PaymentMapper;
import io.seata.rm.tcc.api.BusinessActionContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * ⽀付服务实现类，负责处理⽀付相关的业务逻辑。
 */
@Slf4j
@Service
public class PaymentActionImpl implements PaymentAction {
    /**
     * 注⼊PaymentMapper，⽤于数据库操作。
     */
    @Resource
    PaymentMapper paymentMapper;

    /**
     * 写⼊⽀付数据，设置tx_state=0的含义是该数据事务未完成，⽬前不⽣效。
     *
     * @param actionContext 业务动作上下⽂，包含事务上下⽂和动作参数。
     * @param payment       ⽀付信息。
     * @return 总是返回true，表示准备步骤成功。
     */
    @Override
    @Transactional
    public boolean prepare(BusinessActionContext actionContext, Payment payment) {
        payment.setTxState(0);
        log.info("prepare():{}", payment);
        paymentMapper.insert(payment);
        return true;
    }

    /**
     * 确认阶段：将tx_state状态设置为1，表示数据已⽣效。
     *
     * @param actionContext 业务动作上下⽂，包含事务上下⽂和动作参数
     *                      * @return 总是返回true，表示确认步骤成功。
     */
    @Override
    @Transactional
    public boolean commit(BusinessActionContext actionContext) {
        //在上下⽂中对象数据已JSONObject类型保存，通过toJavaObject⽅法转回Java对 象
        JSONObject jsonPayment = (JSONObject) actionContext.getActionContext("payment");
        Payment payment = jsonPayment.toJavaObject(Payment.class);
        payment = paymentMapper.selectById(payment.getPaymentId());
        payment.setTxState(1);
        log.info("commit():{}", payment);
        paymentMapper.updateById(payment);
        return true;
    }

    /**
     * ⽀付撤销步骤，⽤于回滚⽀付操作。
     *
     * @param actionContext 业务动作上下⽂，包含事务上下⽂和动作参数。
     * @return 总是返回true，表示撤销步骤成功。
     */
    @Override
    @Transactional
    public boolean rollback(BusinessActionContext actionContext) {
        // 从上下⽂中获取⽀付信息
        JSONObject jsonPayment = (JSONObject) actionContext.getActionContext("payment");
        Payment payment = jsonPayment.toJavaObject(Payment.class);
        log.info("rollback():{}", actionContext.getActionContext("payment"));
        // 根据⽀付ID删除⽀付记录
        paymentMapper.deleteById(payment.getPaymentId());
        return true;
    }
}