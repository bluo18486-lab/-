package com.example.learningplatform.common;

import java.io.Serializable;

/**
 * API响应统一格式
 */
public class Result implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 状态码：200-成功，其他-失败
     */
    private int code;
    
    /**
     * 响应消息
     */
    private String message;
    
    /**
     * 响应数据
     */
    private Object data;
    
    // Getter and Setter methods
    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
    
    /**
     * 成功响应
     */
    public static Result success() {
        Result result = new Result();
        result.setCode(200);
        result.setMessage("success");
        return result;
    }
    
    /**
     * 成功响应带数据
     */
    public static Result success(Object data) {
        Result result = new Result();
        result.setCode(200);
        result.setMessage("success");
        result.setData(data);
        return result;
    }
    
    /**
     * 成功响应带消息
     */
    public static Result success(String message) {
        Result result = new Result();
        result.setCode(200);
        result.setMessage(message);
        return result;
    }
    
    /**
     * 失败响应
     */
    public static Result error() {
        Result result = new Result();
        result.setCode(500);
        result.setMessage("error");
        return result;
    }
    
    /**
     * 失败响应带消息
     */
    public static Result error(String message) {
        Result result = new Result();
        result.setCode(500);
        result.setMessage(message);
        return result;
    }
    
    /**
     * 失败响应带自定义状态码和消息
     */
    public static Result error(int code, String message) {
        Result result = new Result();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
}
