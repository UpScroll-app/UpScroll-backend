package com.brainrot.backend.dto;

public class RegisterRequestDto {
    private String email;
    private String username;
    private String password;
    private String typedOtp;

    public RegisterRequestDto() {}

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getOtp(){ return typedOtp; }
    public void setOtp(String otp){ this.typedOtp = typedOtp; }
}