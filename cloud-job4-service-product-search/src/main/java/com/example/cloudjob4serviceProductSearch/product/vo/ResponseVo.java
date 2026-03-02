package com.example.cloudjob4serviceProductSearch.product.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResponseVo {
    private Map<String,String> head ;

    private Object body;

    public ResponseVo() {

        HashMap<String, String> headMap = new HashMap<String, String>();
        headMap.put("H_MSG","交易成功");
        headMap.put("X-B3-TraceId",UUID.randomUUID().toString());
        headMap.put("H_RSP_SEQ", UUID.randomUUID().toString());
        headMap.put("H_STATUS","000000");
        this.head = headMap;
        this.body = null;
    }

    public ResponseVo(HashMap<String, String> headMap, String message, Object data) {
        this.head = headMap;
        this.body = data;
    }

    public ResponseVo(Object data) {
        HashMap<String, String> headMap = new HashMap<String, String>();
        headMap.put("H_MSG","交易成功");
        headMap.put("X-B3-TraceId",UUID.randomUUID().toString());
        headMap.put("H_RSP_SEQ", UUID.randomUUID().toString());
        headMap.put("H_STATUS","000000");
        this.head = headMap;
        this.body = data;
    }

    public Map<String, String> getHead() {
        return head;
    }

    public void setHead(Map<String, String> head) {
        this.head = head;
    }

    public Object getBody() {
        return body;
    }

    public void setBody(Object data) {
        this.body = body;
    }
}