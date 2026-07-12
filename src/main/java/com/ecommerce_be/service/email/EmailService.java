package com.ecommerce_be.service.email;

import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.ecommerce_be.exception.MailException;

import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public void sendOtpMail(String toEmail, String otp){
        try{
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSentDate(new Date());
            message.setSubject("Reset password OTP");
            message.setText(
                "Your OTP to reset password is: " + otp + "\n" +
                "This OTP will expire in 5 minutes.\n" +
                "If you did not request this, please ignore this email."
            );

            mailSender.send(message);

        } catch(MailException e){
            throw new MailException("Cannot sending otp mail");
        }
    }
}
