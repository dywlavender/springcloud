package com.atguigu.springcloud.stateMachine;

public class StatusEventPair<S extends BaseStatus,E extends BaseEvent> {
    private final  S status;
    private final E event;

    public StatusEventPair(S status,E event){
        this.status = status;
        this.event = event;
    }

    @Override
    public boolean equals(Object obj){
        if ((obj instanceof StatusEventPair)) {
            StatusEventPair<S,E> seStatusEventPair = (StatusEventPair<S, E>) obj;
            if (this.status.equals(seStatusEventPair.status) && this.event.equals(seStatusEventPair.event)){
                return true;
            }
        }
        return false;
    }

    @Override
    public int hashCode(){
        return status.hashCode()+event.hashCode();
    }
}
