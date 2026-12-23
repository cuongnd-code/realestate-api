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
    private final String from;
    private final long otpMinutes;

    public SmtpEmailService(JavaMailSender mailSender,
                            Messages messages,
                            @Value("${app.mail.from}") String from,
                            @Value("${app.otp.expiration-minutes}") long otpMinutes) {
        this.mailSender = mailSender;
        this.messages = messages;
        this.from = from;
        this.otpMinutes = otpMinutes;
    }

    @Override
    public void sendOtp(String to, String otp) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(from);
        msg.setTo(to);
        msg.setSubject(messages.get("email.otp.subject"));
        msg.setText(messages.get("email.otp.body", otp, otpMinutes));
        mailSender.send(msg);
    }
}
