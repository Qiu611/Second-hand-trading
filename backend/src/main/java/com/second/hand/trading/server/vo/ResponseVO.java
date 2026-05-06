package com.second.hand.trading.server.vo;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(value = JsonInclude.Include.NON_NULL)
public class ResponseVO<T> {
    private Integer status_code;
    private String msg;
    private T data;

    public static ResponseVO ok() {
        ResponseVO responseVO = new ResponseVO();
        responseVO.setStatus_code(1);
        return responseVO;
    }

    public static <T> ResponseVO ok(T data) {
        ResponseVO<T> responseVO = new ResponseVO<>();
        responseVO.setStatus_code(1);
        responseVO.setData(data);
        return responseVO;
    }

    public static ResponseVO fail(String msg) {
        ResponseVO responseVO = new ResponseVO();
        responseVO.setStatus_code(0);
        responseVO.setMsg(msg);
        return responseVO;
    }

    public static <T> ResponseVO fail(String msg, T data) {
        ResponseVO<T> responseVO = new ResponseVO<>();
        responseVO.setStatus_code(0);
        responseVO.setMsg(msg);
        responseVO.setData(data);
        return responseVO;
    }

    public Integer getStatus_code() {
        return status_code;
    }

    public void setStatus_code(Integer status_code) {
        this.status_code = status_code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public ResponseVO() {
    }

    public ResponseVO(Integer status_code, String msg, T data) {
        this.status_code = status_code;
        this.msg = msg;
        this.data = data;
    }
}
