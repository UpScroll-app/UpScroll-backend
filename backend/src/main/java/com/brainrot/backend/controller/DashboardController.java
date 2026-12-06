package com.brainrot.backend.controller;

import com.brainrot.backend.model.User;
import com.brainrot.backend.service.DashboardService;
import com.brainrot.backend.service.UserService;
import com.brainrot.backend.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;


@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private static final Logger logger = LoggerFactory.getLogger(DashboardController.class);
    private final UserService userService;
    private final DashboardService dashboardService;
     public DashboardController(UserService userService, JwtUtil jwtUtil, DashboardService dashboardService) {
        this.userService = userService;
        this.dashboardService = dashboardService;
    }
    @GetMapping("/aura")
    public ResponseEntity<?> getAuraPoints(Authentication authentication){
         try{
             String email = authentication.getName();
             User user = userService.getUserByEmail(email);
             return ResponseEntity.ok(Map.of("totalAuraPoints", user.getAuraPoints()));
         } catch (IllegalArgumentException e) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
         }
    }
    @GetMapping("/streaks")
    public ResponseEntity<?> getUserStreaks(Authentication authentication){
        try{
            String email = authentication.getName();
            return ResponseEntity.ok(dashboardService.getUserStreaks(email));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
