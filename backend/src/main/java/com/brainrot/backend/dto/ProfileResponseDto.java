package com.brainrot.backend.dto;

import java.time.LocalDateTime;

public class ProfileResponseDto {
   private String username;
   private String email;
   private String avatarUrl;
   private LocalDateTime joinedAt;
   public ProfileResponseDto(){}
   public ProfileResponseDto(String username, String email, String avatarUrl, LocalDateTime joinedAt){
       this.username = username;
       this.email = email;
       this.avatarUrl = avatarUrl;
       this.joinedAt = joinedAt;
   }
   public String getUsername(){
       return username;
   }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
}
