package com.brainrot.backend.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private final JavaMailSender mailSender;
    public EmailService(JavaMailSender mailSender){
        this.mailSender = mailSender;
    }
    public void sendOtpEmail(String toEmail,String otpCode){
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Your UpScroll Verification Code");
        message.setText("Here is your Code: "+ otpCode);
        mailSender.send(message);
    }

}
