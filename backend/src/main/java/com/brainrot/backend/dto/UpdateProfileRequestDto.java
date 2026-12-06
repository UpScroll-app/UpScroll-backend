package com.brainrot.backend.dto;

public class UpdateProfileRequestDto {
    private String username;
    private String avatarUrl;
    public UpdateProfileRequestDto(){}

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getAvatarUrl(){
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

}
