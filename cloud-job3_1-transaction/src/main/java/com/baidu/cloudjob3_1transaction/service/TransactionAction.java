package com.baidu.cloudjob3_1transaction.service;

import com.baidu.cloudjob3_1transaction.entity.Transaction;
import io.seata.rm.tcc.api.BusinessActionContext;
import io.seata.rm.tcc.api.BusinessActionContextParameter;
import io.seata.rm.tcc.api.LocalTCC;
import io.seata.rm.tcc.api.TwoPhaseBusinessAction;

/**
 * 交易⾏为接⼝，定义了TCC事务的三个阶段：预处理（Prepare）、确认（Commit）和取消（Ro
 llback）。
 * 使⽤@LocalTCC注解标记该接⼝为本地TCC事务参与者。
 */
@LocalTCC
public interface TransactionAction {
    /**
     * 预处理阶段。
     *
     * @param actionContext 事务上下⽂，⽤于传递事务相关信息。
     * @param transaction 交易实体对象，包含交易详细信息。
     * 通过@BusinessActionContextParameter注解从上下⽂中 获取参数。
     * @return 布尔值，表示预处理操作是否成功。
     */
    @TwoPhaseBusinessAction(name = "TccTransactionAction", commitMethod =
            "commit", rollbackMethod = "rollback")
    boolean prepare(BusinessActionContext actionContext,
                    @BusinessActionContextParameter(paramName = "transaction") Transaction transaction);
                            /**
                             * 确认阶段。
                             *
                             * @param actionContext 事务上下⽂，包含预处理阶段时的业务数据和上下⽂信息。
                             * @return 布值，表示提交操作是否成功。
                            */
                            boolean commit(BusinessActionContext actionContext);
/**
 * 取消阶段。
 *
 * @param actionContext 事务上下⽂，⽤于识别需要回滚的事务。
 * @return 布尔值，表示取消操作是否成功。
 */

boolean rollback(BusinessActionContext actionContext); }
