//package com.brainrot.backend.service;
//
//import org.springframework.mail.SimpleMailMessage;
//import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.stereotype.Service;
//
//@Service
//public class EmailService {
//    private final JavaMailSender mailSender;
//    public EmailService(JavaMailSender mailSender){
//        this.mailSender = mailSender;
//    }
//    public void sendOtpEmail(String toEmail,String otpCode){
//        SimpleMailMessage message = new SimpleMailMessage();
//        message.setTo(toEmail);
//        message.setSubject("Your UpScroll Verification Code");
//        message.setText("Here is your Code: "+ otpCode);
//        mailSender.send(message);
//    }
//
//}
package com.brainrot.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class EmailService {

    @Value("${brevo.api.key}")
    private String brevoApiKey;

    @Value("${mail.sender}")
    private String mailSender;

    private final RestTemplate restTemplate = new RestTemplate();

    public void sendOtpEmail(String toEmail, String otpCode) {
        String url = "https://api.brevo.com/v3/smtp/email";

        // Set up headers with your Brevo API key
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("api-key", brevoApiKey);

        // Build the email body payload
        Map<String, Object> body = Map.of(
                "sender", Map.of("email", mailSender, "name", "UpScroll"),
                "to", new Object[]{ Map.of("email", toEmail) },
                "subject", "Your UpScroll Verification Code",
                "htmlContent", "<html><body><h2>Your OTP Code is: <b>" + otpCode + "</b></h2><p>Enter this code to begin your journey.</p></body></html>"
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            if (response.getStatusCode().is2xxSuccessful()) {
                System.out.println("OTP email successfully sent via Brevo HTTP API to " + toEmail);
            } else {
                System.err.println("Failed to send email via Brevo. Response: " + response.getBody());
            }
        } catch (Exception e) {
            System.err.println("Error calling Brevo HTTP API: " + e.getMessage());
            throw new RuntimeException("Email delivery failed.");
        }
    }
}
