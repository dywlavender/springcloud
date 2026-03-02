package com.baidu.cloudspoon.config;

import com.baidu.cloudspoon.TransferChannel;
import com.baidu.cloudspoon.service.ITransferExecutor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TransferExecutorFactory {

    private final List<ITransferExecutor> executors;

    public TransferExecutorFactory(List<ITransferExecutor> executors) {
        this.executors = executors;
    }

    public ITransferExecutor getExecutor(TransferChannel channel) {
        return executors.stream()
                .filter(e -> e.supports(channel))
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException("不支持的转账渠道：" + channel)
                );
    }
}