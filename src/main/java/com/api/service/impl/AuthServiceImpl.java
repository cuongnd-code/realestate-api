package com.api.service.impl;

import com.api.constant.SecurityConstants;
import com.api.dto.request.LoginRequest;
import com.api.dto.request.ResendOtpRequest;
import com.api.dto.request.VerifyOtpRequest;
import com.api.dto.response.AuthResponse;
import com.api.entity.User;
import com.api.exception.BusinessException;
import com.api.repository.UserRepository;
import com.api.security.JwtService;
import com.api.service.AuthService;
import com.api.service.EmailService;
import com.api.service.OtpService;
import com.api.util.OtpUtil;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;
    private final OtpService otpService;
    private final int otpLength;
    private final int maxOtpAttempts;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService,
                           EmailService emailService,
                           OtpService otpService,
                           @Value("${app.otp.length}") int otpLength,
                           @Value("${app.otp.max-attempts}") int maxOtpAttempts) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.emailService = emailService;
        this.otpService = otpService;
        this.otpLength = otpLength;
        this.maxOtpAttempts = maxOtpAttempts;
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest loginRequest) {
        User authenticatedUser = findUserByLoginIdentifier(loginRequest.identifier().trim())
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "error.auth.bad-credentials"));
        if (!passwordEncoder.matches(loginRequest.password(), authenticatedUser.getPasswordHash())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "error.auth.bad-credentials");
        }
        // Kiểm tra xác thực SAU khi mật khẩu đúng: trả cờ + email để FE chuyển sang màn hình xác thực OTP.
        if (!authenticatedUser.isEmailVerified()) {
            return AuthResponse.otpRequired(authenticatedUser.getEmail());
        }
        return buildVerifiedToken(authenticatedUser, loginRequest.rememberMe());
    }

    @Override
    @Transactional
    public AuthResponse verifyOtp(VerifyOtpRequest verifyOtpRequest) {
        String normalizedEmail = verifyOtpRequest.email().trim().toLowerCase();
        User targetUser = userRepository.findByEmailAndDeletedFalse(normalizedEmail)
                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "error.otp.invalid"));
        if (targetUser.isEmailVerified()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "error.otp.already-verified");
        }
        OtpService.OtpData storedOtpData = otpService.get(normalizedEmail)
                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "error.otp.expired"));
        if (storedOtpData.attempts() >= maxOtpAttempts) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "error.otp.too-many-attempts");
        }
        if (!passwordEncoder.matches(verifyOtpRequest.otp(), storedOtpData.hash())) {
            otpService.incrementAttempts(normalizedEmail);
            throw new BusinessException(HttpStatus.BAD_REQUEST, "error.otp.wrong");
        }
        userRepository.markEmailVerified(targetUser.getId());
        otpService.delete(normalizedEmail);
        return buildVerifiedToken(targetUser, false);
    }

    @Override
    @Transactional(readOnly = true)
    public void resendOtp(ResendOtpRequest resendOtpRequest) {
        // Luôn trả thành công để không lộ email nào đã đăng ký.
        userRepository.findByEmailAndDeletedFalse(resendOtpRequest.email().trim().toLowerCase())
                .filter(existingUser -> !existingUser.isEmailVerified())
                .ifPresent(unverifiedUser -> issueOtpForEmail(unverifiedUser.getEmail()));
    }

    private Optional<User> findUserByLoginIdentifier(String loginIdentifier) {
        return loginIdentifier.contains("@")
                ? userRepository.findByEmailAndDeletedFalse(loginIdentifier.toLowerCase())
                : userRepository.findByPhoneAndDeletedFalse(loginIdentifier);
    }

    private void issueOtpForEmail(String recipientEmail) {
        String generatedOtp = OtpUtil.generateNumericOtp(otpLength);
        otpService.save(recipientEmail, passwordEncoder.encode(generatedOtp));
        emailService.sendOtp(recipientEmail, generatedOtp);
    }

    private AuthResponse buildVerifiedToken(User authenticatedUser, boolean rememberMe) {
        return AuthResponse.verified(
                jwtService.generate(authenticatedUser.getId(), rememberMe),
                SecurityConstants.TOKEN_TYPE,
                jwtService.ttl(rememberMe).toSeconds());
    }
}
