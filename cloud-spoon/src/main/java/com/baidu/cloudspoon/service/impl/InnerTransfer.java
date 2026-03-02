package com.baidu.cloudspoon.service.impl;

import com.baidu.cloudspoon.TransferChannel;
import com.baidu.cloudspoon.cache.dto.TransferOrder;
import com.baidu.cloudspoon.service.ITransferExecutor;
import org.springframework.stereotype.Service;

@Service
public class InnerTransfer implements ITransferExecutor {

    @Override
    public boolean supports(TransferChannel channel) {
        return channel == TransferChannel.INNER;
    }

    @Override
    public boolean transfer(TransferOrder transferOrder) {
        return false;
    }
}
