package com.brainrot.backend.service;

import com.brainrot.backend.model.User;
import com.brainrot.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.Random;


@Service
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public UserService(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder, EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    //signup
    public User registerUser(String email, String username, String rawPassword) {
        if (email == null || username == null || rawPassword == null) {
            logger.error("Signup blocked: frontend send null data");
            throw new IllegalArgumentException("Email, username, and password must not be null");
        }
        String safeEmail = email.trim().toLowerCase();
        String safeUsername = username.trim();

        User existingUser = userRepository.findByEmail(safeEmail).orElse(null);
        if (existingUser != null) {
            if (existingUser.isVerified()) {
                logger.warn("Signup blocked : Email [{}] is already registered and verified", safeEmail);
                throw new IllegalArgumentException("Email already registered and verified");
            } else {
                logger.info("Ghost account detected for email [{}]. Proceeding with re-registration.", safeEmail);
                userRepository.delete(existingUser);
                userRepository.flush();
            }
        }
        User existingUsernameUser = userRepository.findByUsername(safeUsername).orElse(null);
        if (existingUsernameUser != null) {
            if (existingUsernameUser.isVerified()) {
                logger.warn("Signup blocked : Username [{}] is already registered and verified", safeUsername);
                throw new IllegalArgumentException("Username already registered and verified");
            } else {
                logger.info("Ghost account detected for username [{}]. Proceeding with re-registration.", safeUsername);
                userRepository.delete(existingUsernameUser);
                userRepository.flush();
            }
        }
        String hashedPass = passwordEncoder.encode(rawPassword);
        String generatedOtp = String.format("%06d", new Random().nextInt(1000000));
        User newUser = new User(safeEmail, safeUsername, hashedPass);
        newUser.setOtp(generatedOtp);
        newUser.setOtpAttempts(0);
        newUser.setVerified(false);
        newUser.setLastOtpSentAt(java.time.LocalDateTime.now());
        try {
            User savedUser = userRepository.save(newUser);
            emailService.sendOtpEmail(safeEmail, generatedOtp);
            logger.info("new user registered with email : [{}]", safeEmail);
            return savedUser;
        } catch (DataIntegrityViolationException e) {
            logger.error("Race condition caught: Email [{}] was registered simultaneously.", safeEmail);
            return null;
        }

    }

    //login
    public User authenticateUser(String email, String rawPassword) {
        if (email == null || rawPassword == null) {
            logger.error("Login blocked: Frontend sent null credentials.");
            return null;
        }
        String safeEmail = email.trim().toLowerCase();
        Optional<User> existingUserOpt = userRepository.findByEmail(safeEmail);
        if (existingUserOpt.isEmpty()) {
            logger.warn("Login failed: Email [{}] not found.", safeEmail);
            return null;
        }
        User user = existingUserOpt.get();
        // String hashedAttempt = HashUtil.hashPassword(rawPassword);

        if (passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            logger.info("Successful login for email: [{}]", safeEmail);
            return user; // Passwords match!
        } else {
            logger.warn("Login failed: Wrong password for [{}]", safeEmail);
            return null; // Wrong password!
        }
    }

    public boolean verifyUserOtp(String email, String typedOtp) {
        if (typedOtp == null || email == null) return false;
        String safeEmail = email.toLowerCase().trim();
        User user = userRepository.findByEmail(safeEmail).orElse(null);
        if (user != null) {
            logger.info("Verifying OTP for email: [{}]", safeEmail);
            if (user.getOtpAttempts() >= 5) {
                throw new RuntimeException("Maximum OTP attempts exceeded, please request a new OTP");
            }
            if (user.getLastOtpSentAt() != null) {
                long secondsSinceLastOtp = ChronoUnit.SECONDS.between(user.getLastOtpSentAt(), java.time.LocalDateTime.now());
                if (secondsSinceLastOtp > 300) { // 5 minutes
                    throw new RuntimeException("OTP has expired, please request a new OTP");
                }
            }

            if (typedOtp.equals(user.getOtp())) {
                user.setVerified(true);
                user.setOtp(null);
                user.setOtpAttempts(0);
                userRepository.save(user);
                return true;
            } else {
                user.setOtpAttempts(user.getOtpAttempts() + 1);
                userRepository.save(user);
                logger.warn("Incorrect OTP attempt [{}] for email: [{}]", user.getOtpAttempts(),
                        safeEmail);
            }
        }
        return false;
    }

    public boolean resendOtp(String email) {
        if (email == null) {
            return false;
        }
        String safeEmail = email.toLowerCase().trim();
        User user = userRepository.findByEmail(safeEmail).orElse(null);
        if (user == null || user.isVerified()) {
            return false;
        }
        if (user.getLastOtpSentAt() != null) {
            long secondsSinceLastOtp = ChronoUnit.SECONDS.between(user.getLastOtpSentAt(), java.time.LocalDateTime.now());
            if (secondsSinceLastOtp < 60) {
                throw new RuntimeException("Please wait for 1 minute before requesting a new OTP");
            }
        }

        String newOtp = String.format("%06d", new Random().nextInt(999999));
        user.setOtp(newOtp);
        user.setOtpAttempts(0);
        user.setLastOtpSentAt(java.time.LocalDateTime.now());
        userRepository.save(user);
        emailService.sendOtpEmail(safeEmail, newOtp);
        return true;
    }
    public User getUserByEmail(String email){
        if(email==null){
            logger.error("Email cannot be null");
            throw new IllegalArgumentException("Email cannot be null");
        }
        String safeEmail = email.toLowerCase().trim();
        User user = userRepository.findByEmail(safeEmail).orElseThrow(() -> new IllegalArgumentException("User not found"));
        return user;
    }
    public User updateProfile(String email, String newUsername,String newAvatarUrl){
        User user = getUserByEmail(email);
        if(newUsername!=null && !newUsername.isBlank()){
            String safeUsername = newUsername.trim();
            Optional<User> existingUsernameUser = userRepository.findByUsername(safeUsername);
            if(existingUsernameUser.isPresent() && !existingUsernameUser.get().getEmail().equals(user.getEmail())){
                logger.warn("Profile update blocked Username [{}] is already taken", safeUsername);
                throw new IllegalArgumentException("username already taken");
            }
            user.setUsername(safeUsername);
        }
        if(newAvatarUrl!=null && !newAvatarUrl.isBlank()) {
            user.setAvatarUrl(newAvatarUrl.trim());
        }

        return userRepository.save(user);
    }
}

