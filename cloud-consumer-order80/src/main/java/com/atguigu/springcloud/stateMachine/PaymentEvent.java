package com.atguigu.springcloud.stateMachine;

public enum PaymentEvent implements BaseEvent{
    PAY_CREATE("PAY_CREATE"),
    PAY_PROCESS("PAY_PROCESS"),
    PAY_SUCCESS("PAY_SUCCESS"),
    PAY_FAIL("PAY_FAIL");

    private String event;
    PaymentEvent(String event){
        this.event = event;
    }
}
