package com.baidu.cloudjob3_1transaction.service;

import com.alibaba.fastjson.JSONObject;
import com.baidu.cloudjob3_1transaction.entity.Transaction;
import com.baidu.cloudjob3_1transaction.mapper.TransactionMapper;
import io.seata.rm.tcc.api.BusinessActionContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * 交易动作实现类，作为TCC模式中的尝试阶段和确认/取消阶段的实现。
 */
@Slf4j
@Service
public class TransactionActionImpl implements TransactionAction {
    @Resource
    private TransactionMapper transactionMapper;
    /**
     * 尝试阶段：初始化交易状态，tx_state=0的含义是该数据事务未完成，⽬前不⽣效。
     * @param actionContext 业务动作上下⽂，包含事务上下⽂信息。
     * @param transaction 交易实体，封装了交易信息。
     * @return 总是返回true，指示尝试阶段成功。
     */
    @Override
    @Transactional
    public boolean prepare(BusinessActionContext actionContext, Transaction transaction) {
        // 设置交易状态为初始化
        transaction.setTxState(0);
        log.info("prepare():{}", transaction);
        // 将交易信息插⼊数据库
        transactionMapper.insert(transaction);
        return true;
    }
/**
 * 确认阶段：将tx_state状态设置为1，表示数据已⽣效。
 * @param actionContext 业务动作上下⽂，包含事务上下⽂信息。
 * @return 总是返回true，指示确认阶段成功。
 */
@Override
@Transactional
public boolean commit(BusinessActionContext actionContext) {
    // 从上下⽂中获取交易信息
    JSONObject jsonTransaction = actionContext.getActionContext("transaction", JSONObject.class);
            Transaction transaction = jsonTransaction.toJavaObject(Transaction
                    .class);
    transaction.setTxState(1);
    log.info("commit():{}", transaction);
    // 更新数据库中的交易信息
    transactionMapper.updateById(transaction);
    return true;
}
    /**
     * 取消阶段：删除交易记录。
     * @param actionContext 业务动作上下⽂，包含事务上下⽂信息。
     * @return 总是返回true，指示取消阶段成功。
     */
    @Override
    @Transactional
    public boolean rollback(BusinessActionContext actionContext) {
        // 从上下⽂中获取交易信息
        JSONObject jsonTransaction = actionContext.getActionContext("transaction", JSONObject.class);
                Transaction transaction = jsonTransaction.toJavaObject(Transaction
                        .class);
        log.info("rollback():{}", transaction);
        // 从数据库中删除交易记录
        transactionMapper.deleteById(transaction);
        return true;
    } }
