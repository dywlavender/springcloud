package com.atguigu.springcloud.stateMachine;

public enum PaymentStatus implements BaseStatus{
    INIT("INIT","初始化"),
    PAYING("PAYING","支付中"),
    PAID("PAID","支付成功"),
    FAILED("FAILED","支付失败");


    private static final StateMachine<PaymentStatus,PaymentEvent> STATE_MACHINE = new StateMachine<>();
    static {
        STATE_MACHINE.accept(null,PaymentEvent.PAY_CREATE,INIT);
        STATE_MACHINE.accept(INIT,PaymentEvent.PAY_PROCESS,PAYING);
        STATE_MACHINE.accept(PAYING,PaymentEvent.PAY_SUCCESS,PAID);
        STATE_MACHINE.accept(PAYING,PaymentEvent.PAY_FAIL,FAILED);

    }

    private String status;
    private String description;
    PaymentStatus(String status,String description){
        this.status = status;
        this.description = description;
    }

    public static PaymentStatus getTargetStatus(PaymentStatus status,PaymentEvent event){
        return STATE_MACHINE.getTargetStatus(status,event);
    }


}
