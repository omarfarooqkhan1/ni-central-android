package com.pro.centralelectronics.model;

import com.google.gson.annotations.SerializedName;

public class OtpRequest {
    @SerializedName("user_id")
    private int userId;
    
    @SerializedName("code")
    private String otp;

    public OtpRequest(int userId, String otp) {
        this.userId = userId;
        this.otp = otp;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }
}
