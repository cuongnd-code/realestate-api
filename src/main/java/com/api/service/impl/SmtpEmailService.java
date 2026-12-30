package com.api.service.impl;

import com.api.config.Messages;
import com.api.service.EmailService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/** Gửi OTP qua SMTP, nội dung lấy từ messages*.properties theo ngôn ngữ request. */
@Service
public class SmtpEmailService implements EmailService {
    private final JavaMailSender mailSender;
    private final Messages messages;
    private final String senderEmail;
    private final long otpExpirationMinutes;

    public SmtpEmailService(JavaMailSender mailSender,
                            Messages messages,
                            @Value("${app.mail.from}") String senderEmail,
                            @Value("${app.otp.expiration-minutes}") long otpExpirationMinutes) {
        this.mailSender = mailSender;
        this.messages = messages;
        this.senderEmail = senderEmail;
        this.otpExpirationMinutes = otpExpirationMinutes;
    }

    @Override
    public void sendOtp(String recipientEmail, String otpCode) {
        SimpleMailMessage otpMailMessage = new SimpleMailMessage();
        otpMailMessage.setFrom(senderEmail);
        otpMailMessage.setTo(recipientEmail);
        otpMailMessage.setSubject(messages.get("email.otp.subject"));
        otpMailMessage.setText(messages.get("email.otp.body", otpCode, otpExpirationMinutes));
        mailSender.send(otpMailMessage);
    }
}
