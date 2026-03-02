package com.atguigu.springcloud.stateMachine;

public class PaymentMode {
    private PaymentStatus lastStatus;
    private PaymentStatus currentStatus;

    public void transferStatusByEvent(PaymentEvent event){
        PaymentStatus targetStatus = PaymentStatus.getTargetStatus(currentStatus, event);
        if (targetStatus != null){
            lastStatus = currentStatus;
            currentStatus = targetStatus;
        } else {
            throw new RuntimeException("");
        }


    }
}
