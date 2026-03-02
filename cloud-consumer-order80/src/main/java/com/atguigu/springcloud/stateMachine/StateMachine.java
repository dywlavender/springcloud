package com.atguigu.springcloud.stateMachine;

import java.util.HashMap;
import java.util.Map;

public class StateMachine<S extends BaseStatus,E extends BaseEvent>{
    private final Map<StatusEventPair<S,E>,S> statusEventPairSMap = new HashMap<>();

    public void accept(S sourceStatus,E event,S targetStatus){
        statusEventPairSMap.put(new StatusEventPair<>(sourceStatus,event),targetStatus);
    }

    public S getTargetStatus(S sourceStatus,E event){
        return statusEventPairSMap.get(new StatusEventPair<>(sourceStatus,event));
    }
}
