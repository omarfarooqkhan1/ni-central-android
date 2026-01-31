package com.pro.centralelectronics.model;

import com.google.gson.annotations.SerializedName;

public class ResendOtpRequest {
    @SerializedName("user_id")
    private int userId;

    public ResendOtpRequest(int userId) {
        this.userId = userId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
}