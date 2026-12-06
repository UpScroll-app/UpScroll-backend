package com.brainrot.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.sql.Time;
import java.time.LocalDateTime;
import java.util.Date;

@Entity
@Table(name = "app_users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String email;
    @Column(nullable = false, unique = true)
    private String username;
    @JsonIgnore
    @Column(nullable = false)
    private String passwordHash;
    @Column(nullable = false)
    private int totalAuraPoints = 0;
    @Column(name = "otp", length = 6)
    private String otp;
    private boolean isVerified;
    private LocalDateTime lastOtpSentAt;
    private int otpAttempts;
    private String resetToken;
    private LocalDateTime resetTokenExpiresAt;
    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;
    @Column(name = "joined_at", nullable = false)
    private LocalDateTime joinedAt = LocalDateTime.now();


    // @ElementCollection
    // private Map<String, GameResult> completedGames = new HashMap<>();
    public User() {
    }

    public User(String email, String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.totalAuraPoints = 0;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getOtp(){
        return otp;
    }
    public void setOtp(String otp){
        this.otp = otp;
    }
    public boolean isVerified(){
        return isVerified;
    }

    public void setVerified(boolean verified) {
        this.isVerified = verified;
    }

    public LocalDateTime getLastOtpSentAt(){
        return lastOtpSentAt;
    }

    public void setLastOtpSentAt(LocalDateTime lastOtpSentAt) {
        this.lastOtpSentAt = lastOtpSentAt;
    }
    public String getResetToken(){
        return resetToken;
    }
    public void setResetToken(String resetToken){
        this.resetToken = resetToken;
    }

    public LocalDateTime getResetTokenExpiresAt() {
        return resetTokenExpiresAt;
    }

    public void setResetTokenExpiresAt(LocalDateTime resetTokenExpiresAt) {
        this.resetTokenExpiresAt = resetTokenExpiresAt;
    }
    public int getOtpAttempts(){
        return otpAttempts;
    }

    public void setOtpAttempts(int otpAttempts) {
        this.otpAttempts = otpAttempts;
    }
    public String getAvatarUrl(){
        return avatarUrl;
    }
    public void setAvatarUrl(String avatarUrl){
        this.avatarUrl = avatarUrl;
    }
   public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public int getAuraPoints() {
        return this.totalAuraPoints;
    }

    public void addAuraPoints(int pointsToAdd) {
        this.totalAuraPoints += pointsToAdd;
    }


}