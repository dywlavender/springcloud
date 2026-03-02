package com.baidu.cloudjob3_1aggregation.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL) // 指定序列化时忽略null值
public class ResponseVO {
    /** 响应状态码，"0" 表示成功 */
    private String code;
    /** 响应消息，"success" 表示操作成功 */
    private String message;
    /** 响应数据内容，可以是任意类型 */
    private Object data;
    /**
     * ⽆参构造函数，初始化默认值。
     * 状态码为"0"表示成功，消息为"success"，数据为null。
     */
    public ResponseVO() {
        this.code = "0";
        this.message = "success";
        this.data = null;
    }
    /**
     * 带所有参数的构造函数。
     *
     * @param code 响应状态码
     * @param message 响应消息
     * @param data 响应数据
     */
    public ResponseVO(String code, String message, Object data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }
    /**
     * 只包含响应数据的构造函数，适⽤于仅需返回数据的场景。
     * 状态码默认为"0"表示成功，消息默认为"success"。
     *
     * @param data 响应数据
     */
    public ResponseVO(Object data) {
        this.code = "0";
        this.message = "success";
        this.data = data;
    } }
