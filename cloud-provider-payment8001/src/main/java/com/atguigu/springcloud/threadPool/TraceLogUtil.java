package com.atguigu.springcloud.threadPool;

import org.slf4j.MDC;

import java.util.UUID;

public class TraceLogUtil {

    public static void setTraceId(){
        MDC.put("traceId", UUID.randomUUID().toString());
    }


}
