package com.pro.centralelectronics.model;

import com.google.gson.annotations.SerializedName;

public class ApiResponse<T> {
    @SerializedName("data")
    private T data;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("status")
    private String status;
    
    @SerializedName("code")
    private String code;

    public T getData() {
        return data;
    }

    public String getMessage() {
        return message;
    }

    public String getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }

    public boolean isSuccess() {
        return "success".equals(status) || data != null;
    }
}