package com.brainrot.backend.controller;

import com.brainrot.backend.dto.*;
import com.brainrot.backend.model.User;
import com.brainrot.backend.service.UserService;
import com.brainrot.backend.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@CrossOrigin(origins = "https://upscroll-tau.vercel.app")
@RestController
@RequestMapping("/api/users")
public class UserController {
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;
    private final JwtUtil jwtUtil;

    public UserController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }
 //signup endpoint
   @PostMapping("/register")
   public ResponseEntity<?> register(@RequestBody RegisterRequestDto request) {
       if (request == null || request.getEmail() == null) {
           logger.error("Registration failed: Received empty or invalid payload.");
           return ResponseEntity.badRequest().build(); // Returns 400 Bad Request
       }
       try {
           logger.info("Incoming registration request for email: [{}]", request.getEmail());
           User newUser = userService.registerUser(request.getEmail(), request.getUsername(), request.getPassword());
           return ResponseEntity.ok().body(Map.of("message", "Registration Successfull.Please check your email for otp", "email", newUser.getEmail()));
       } catch (IllegalArgumentException e) {
           return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
       }

   }

    @PostMapping("/login")
    public ResponseEntity<UserProfileDto> login(@RequestBody LoginRequestDto request) {
        logger.info("Incoming login request for email: [{}]", request.getEmail());

        User authenticatedUser = userService.authenticateUser(request.getEmail(), request.getPassword());

        if (authenticatedUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (!authenticatedUser.isVerified()) {
            logger.warn("Login blocked: User [{}] is not verified yet.", authenticatedUser.getEmail());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build(); // Returns 403 Forbidden
        }
        String token = jwtUtil.generateToken(authenticatedUser.getEmail());
        logger.info("Generated JWT token for user: [{}]", authenticatedUser.getEmail());
        UserProfileDto profile = new UserProfileDto(authenticatedUser.getUsername(), authenticatedUser.getAuraPoints());
        return ResponseEntity.ok().header("Authorization", "Bearer " + token).body(profile);
    }

    @PostMapping("/verifyOtp")
    public ResponseEntity<?>verifyOtp(@RequestBody Map<String,String> request){
        String email = request.get("email");
        String otp = request.get("otp");
        if(email==null || otp==null){
            return ResponseEntity.badRequest().body("Email or OTP is missing");
        }
        logger.info("Incoming OTP verification request for email: [{}]", email);
        try {
            boolean isVerified = userService.verifyUserOtp(email, otp);
            if (isVerified) {
                String token = jwtUtil.generateToken(email);
                return ResponseEntity.ok().header("Authorization", "Bearer " + token).body(Map.of("message","User Verified Successfully","token",token));
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid OTP");
            }}catch(RuntimeException e){
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(e.getMessage());
            }

        }
        @PostMapping("/resendOtp")
        public ResponseEntity<?> resendOtp(@RequestBody Map<String,String> request){
            String email = request.get("email");
            if(email==null){
                return ResponseEntity.badRequest().body("Email is missing");
            }
            logger.info("Incoming OTP resend request for email: [{}]", email);
            try {
                boolean success = userService.resendOtp(email);
                if(success) {
                    return ResponseEntity.ok().body(Map.of("message", "OTP resent successfully"));
                } else {
                    return  ResponseEntity.badRequest().body("could not resend otp. user may not exist or is already verified");
                }
            } catch (RuntimeException e) {
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(e.getMessage());
            }
        }
        @GetMapping("/profile")
        public ResponseEntity<?> getProfile(Authentication authentication){
            try{
                String email = authentication.getName();
                User user = userService.getUserByEmail(email);
                ProfileResponseDto profile = new ProfileResponseDto(user.getUsername(), user.getEmail(),user.getAvatarUrl(),user.getJoinedAt());
                return ResponseEntity.ok().body(profile);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
            }
        }
        @PutMapping("/profile")
        public ResponseEntity<?> updateProfile(Authentication authentication , @RequestBody UpdateProfileRequestDto requestDto){
            try{
                String email = authentication.getName();
                User updatedUser = userService.updateProfile(email, requestDto.getUsername(), requestDto.getAvatarUrl());
                ProfileResponseDto profile = new ProfileResponseDto(updatedUser.getUsername(), updatedUser.getEmail(),updatedUser.getAvatarUrl(),updatedUser.getJoinedAt());
                return ResponseEntity.ok().body(profile);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
            }
        }
    }







