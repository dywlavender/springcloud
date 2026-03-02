package com.baidu.cloudspoon.service;

import com.baidu.cloudspoon.TransferChannel;
import com.baidu.cloudspoon.cache.dto.TransferOrder;

public interface ITransferExecutor {
    boolean supports(TransferChannel channel);

    boolean transfer(TransferOrder transferOrder);
}
