package com.baidu.cloudspoon.cache.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TransferRule {
    private int id;
    private String bizType; // 业务类型：GUARANTEE_FEE
    private String fromAcctNo;
    private String fromBankName;
    private String fromBankNo;
    private String toAcctNo;
    private String toBankName;
    private String toBankNo;
    private String amount;
    private boolean isInner; // ture: INNER / false:OUTER
    private String summary; //摘要
    private int orderSeq; //执行顺序，先小后大

    private int ratio;

}
