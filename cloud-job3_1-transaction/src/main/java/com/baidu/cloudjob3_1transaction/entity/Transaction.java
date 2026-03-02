package com.baidu.cloudjob3_1transaction.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class Transaction {
    @TableId(type = IdType.AUTO)
    // 交易ID
    private Long transactionId;
    // 基⾦名称
    private String fundName;
    // 基⾦代码
    private String fundCode;
    // 基⾦管理⼈
    private String manager;
    // 基⾦销售商
    private String distributor;
    // 投资者姓名
    private String investorName;
    // 投资者类型
    private String investorType;
    // 投资者证件类型
    private String investorIdType;
    // 投资者证件号码
    private String investorIdNumber;
    // 投资者基⾦账号
    private String investorFundAccount;
    // 投资者交易账号
    private String investorTradeAccount;
    // 申请⽇期
    private String applicationDate;
    // 确认⽇期
    private String confirmDate;
    // 业务类型
    private String businessType;
    // 申请⾦额
    private BigDecimal appliedAmount;
    // 确认⾦额
    private BigDecimal confirmedAmount;
    // 总费⽤
    private BigDecimal totalFees;
    // 单位净值
    private BigDecimal unitNetValue;
    // TA确认号
    private String taConfirmedNumber;
    // TA发起标志
    private Integer taFlag;
    // ⽀付编码
    private Long paymentId;
    // 事务状态：0-数据未⽣效，1-数据已⽣效
    private Integer txState;
}
