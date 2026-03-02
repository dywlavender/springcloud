package com.baidu.cloudspoon.cache.dto;

import lombok.Data;

@Data
public class TransferOrder {
    private int id;
    private String fromAcctNo;
    private String fromBankName;
    private String fromBankNo;
    private String toAcctNo;
    private String toBankName;
    private String toBankNo;
    private String amount;
    private String summary; //摘要

}
