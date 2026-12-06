package com.brainrot.backend.service;

import com.brainrot.backend.dto.StreakResponseDto;
import com.brainrot.backend.model.User;
import com.brainrot.backend.model.UserActivity;
import com.brainrot.backend.repository.UserActivityRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Service
public class DashboardService {

    private final UserService userService;
    private final UserActivityRepository userActivityRepository;

    public DashboardService(UserService userService, UserActivityRepository userActivityRepository) {
        this.userService = userService;
        this.userActivityRepository = userActivityRepository;
    }

    public StreakResponseDto getUserStreaks(String email) {
        // 1. Fetch user & their game history (newest first)
        User user = userService.getUserByEmail(email);
        List<UserActivity> activities = userActivityRepository.findByUserOrderByPlayedAtDesc(user);

        // 2. Extract unique calendar dates
        List<LocalDate> uniqueDates = new ArrayList<>();
        for (UserActivity activity : activities) {
            LocalDate date = activity.getPlayedAt().toLocalDate();
            if (!uniqueDates.contains(date)) {
                uniqueDates.add(date);
            }
        }

        // Guard: brand-new user with 0 games played
        if (uniqueDates.isEmpty()) {
            return new StreakResponseDto(0, 0, List.of());
        }

        // 3. Calculate currentStreak
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));
        LocalDate yesterday = today.minusDays(1);
        int currentStreak = 0;

        if (uniqueDates.get(0).equals(today) || uniqueDates.get(0).equals(yesterday)) {
            LocalDate expectedDate = uniqueDates.get(0);
            for (LocalDate date : uniqueDates) {
                if (date.equals(expectedDate)) {
                    currentStreak++;
                    expectedDate = expectedDate.minusDays(1);
                } else {
                    break;
                }
            }
        }

        // 4. Calculate longestStreak
        int longestStreak = 1;
        int runningStreak = 1;
        for (int i = 1; i < uniqueDates.size(); i++) {
            LocalDate previousDate = uniqueDates.get(i - 1);
            LocalDate currentDate = uniqueDates.get(i);

            if (currentDate.equals(previousDate.minusDays(1))) {
                runningStreak++;
                if (runningStreak > longestStreak) {
                    longestStreak = runningStreak;
                }
            } else {
                runningStreak = 1;
            }
        }

        // 5. Convert LocalDate -> "YYYY-MM-DD" strings for React
        List<String> activeDates = new ArrayList<>();
        for (LocalDate date : uniqueDates) {
            activeDates.add(date.toString());
        }

        return new StreakResponseDto(currentStreak, longestStreak, activeDates);
    }
}