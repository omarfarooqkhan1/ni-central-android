package com.pro.centralelectronics.model;

import com.google.gson.annotations.SerializedName;

public class AuthResponse {
    @SerializedName("message")
    private String message;
    
    @SerializedName("token")
    private String token;
    
    @SerializedName("user")
    private User user;
    
    @SerializedName("user_id")
    private int userId;
    
    @SerializedName("requires_verification")
    private boolean requiresVerification;

    public String getMessage() {
        return message;
    }

    public String getToken() {
        return token;
    }

    public User getUser() {
        return user;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public boolean requiresVerification() {
        return requiresVerification;
    }

    public static class User {
        @SerializedName("id")
        private int id;
        
        @SerializedName("name")
        private String name;
        
        @SerializedName("email")
        private String email;

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getEmail() {
            return email;
        }
    }
}