package com.brainrot.backend.dto;

import java.util.List;

public class StreakResponseDto {
    private int currentStreak;
    private int longestStreak;
    private List<String> activeDates;

    public StreakResponseDto(int currentStreak, int longestStreak, List<String> activeDates) {
        this.currentStreak = currentStreak;
        this.longestStreak = longestStreak;
        this.activeDates = activeDates;
    }
    public int getCurrentStreak() {
        return currentStreak;
    }

    public void setCurrentStreak(int currentStreak) {
        this.currentStreak = currentStreak;
    }

    public int getLongestStreak() {
        return longestStreak;
    }

    public void setLongestStreak(int longestStreak) {
        this.longestStreak = longestStreak;
    }

    public List<String> getActiveDates() {
        return activeDates;
    }

    public void setActiveDates(List<String> activeDates) {
        this.activeDates = activeDates;
    }
}
