package com.baidu.cloudjob3_1payment.service;

import com.baidu.cloudjob3_1payment.entity.Payment;
import io.seata.rm.tcc.api.BusinessActionContext;
import io.seata.rm.tcc.api.BusinessActionContextParameter;
import io.seata.rm.tcc.api.LocalTCC;
import io.seata.rm.tcc.api.TwoPhaseBusinessAction;

/**
 * 定义⽀付服务的TCC（Try-Confirm-Cancel）接⼝，⽤于实现分布式事务的补偿模式。
 * TCC策略包括预处理（Try）、确认（Confirm）和取消（Cancel）三个阶段。
 */
@LocalTCC
public interface PaymentAction {
    /**
     * 预处理阶段
     *
     * @param actionContext 事务上下⽂，⽤于传递事务相关信息。
     * @param payment ⽀付信息实体，包含⽀付所需的所有数据。
     * @return 布尔值，表示预处理是否成功。
     */
    @TwoPhaseBusinessAction(name="TccPaymentAction", commitMethod = "commit", rollbackMethod = "rollback")
            public boolean prepare(BusinessActionContext actionContext,
            @BusinessActionContextParameter(paramName = "payment") Payment payment
            );
            /**
             * 确认阶段
             *
             * @param actionContext 事务上下⽂，⽤于获取预处理阶段保存的数据。
             * @return 布尔值，表示确认操作是否成功。
            */
            public boolean commit(BusinessActionContext actionContext);
    /**
     * 取消阶段
     *
     * @param actionContext 事务上下⽂，⽤于获取需要取消操作的相关信息。
     * @return 布尔值，表示取消操作是否成功。
     */
    public boolean rollback(BusinessActionContext actionContext);
}
