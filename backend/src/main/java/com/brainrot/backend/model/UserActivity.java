package com.brainrot.backend.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;


@Entity
@Table(name = "user_activities")
public class UserActivity {
   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long id;
   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "user_id", nullable = false)
   private User user;
   @Column(name = "game_type", nullable = false)
   private String gameType;
   @Column(name = "aura_earned", nullable = false)
   private int auraEarned;
   @Column(name = "played_at" , nullable = false)
   private LocalDateTime playedAt;

   public UserActivity(){}
   public UserActivity(User user, String gameType, int auraEarned) {
      this.user = user;
      this.gameType = gameType;
      this.auraEarned = auraEarned;
      this.playedAt = LocalDateTime.now();
   }

   public Long getId() {
      return id;
   }

   public void setId(Long id) {
      this.id = id;
   }
   public void setUser(User user) {
      this.user = user;
   }

   public User getUser() {
      return user;
   }

   public int getAuraEarned() {
      return auraEarned;
   }

   public void setAuraEarned(int auraEarned) {
      this.auraEarned = auraEarned;
   }

   public LocalDateTime getPlayedAt() {
      return playedAt;
   }

   public void setPlayedAt(LocalDateTime playedAt) {
      this.playedAt = playedAt;
   }

   public String getGameType() {
      return gameType;
   }

   public void setGameType(String gameType) {
      this.gameType = gameType;
   }
}
