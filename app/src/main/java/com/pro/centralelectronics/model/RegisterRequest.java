package com.pro.centralelectronics.model;

public class RegisterRequest {
    private String name;
    private String email;
    private String password;
    private String password_confirmation;

    public RegisterRequest(String name, String email, String password, String passwordConfirmation) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.password_confirmation = passwordConfirmation;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getPassword_confirmation() {
        return password_confirmation;
    }
}