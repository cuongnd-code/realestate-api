package com.api.service.impl;

import com.api.constant.SecurityConstants;
import com.api.dto.request.*;
import com.api.dto.response.AuthResponse;
import com.api.dto.response.ServiceResult;
import com.api.entity.User;
import com.api.exception.ErrorCode;
import com.api.repository.UserRepository;
import com.api.security.JwtService;
import com.api.service.AuthService;
import com.api.service.EmailService;
import com.api.service.OtpService;
import com.api.util.OtpUtil;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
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
    private final int maxAttempts;

    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder,
                           JwtService jwtService, EmailService emailService,
                           OtpService otpService,
                           @Value("${app.otp.length}") int otpLength,
                           @Value("${app.otp.max-attempts}") int maxAttempts) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.emailService = emailService;
        this.otpService = otpService;
        this.otpLength = otpLength;
        this.maxAttempts = maxAttempts;
    }

    @Override
    @Transactional(readOnly = true)
    public ServiceResult<AuthResponse> login(LoginRequest req) {
        Optional<User> opt = findByIdentifier(req.identifier().trim());
        if (opt.isEmpty() || !passwordEncoder.matches(req.password(), opt.get().getPasswordHash())) {
            return ServiceResult.fail(ErrorCode.BAD_CREDENTIALS);
        }
        User u = opt.get();
        // Chỉ kiểm tra xác thực SAU khi mật khẩu đúng; chỉ báo lỗi, không tự gửi OTP.
        if (!u.isEmailVerified()) {
            return ServiceResult.fail(ErrorCode.ACCOUNT_NOT_VERIFIED);
        }
        return ServiceResult.ok(buildToken(u, req.rememberMe()));
    }

    @Override
    @Transactional
    public ServiceResult<AuthResponse> verifyOtp(VerifyOtpRequest req) {
        String email = req.email().trim().toLowerCase();
        Optional<User> optUser = userRepository.findByEmail(email);
        if (optUser.isEmpty()) return ServiceResult.fail(ErrorCode.OTP_INVALID);

        User u = optUser.get();
        if (u.isEmailVerified()) return ServiceResult.fail(ErrorCode.ALREADY_VERIFIED);

        Optional<OtpService.OtpData> optOtp = otpService.get(email);
        if (optOtp.isEmpty()) return ServiceResult.fail(ErrorCode.OTP_EXPIRED);

        OtpService.OtpData otpData = optOtp.get();
        if (otpData.attempts() >= maxAttempts) return ServiceResult.fail(ErrorCode.OTP_TOO_MANY_ATTEMPTS);

        if (!passwordEncoder.matches(req.otp(), otpData.hash())) {
            otpService.incrementAttempts(email);
            return ServiceResult.fail(ErrorCode.OTP_WRONG);
        }
        userRepository.markVerified(u.getId());
        otpService.delete(email);
        return ServiceResult.ok(buildToken(u, false));
    }

    @Override
    @Transactional(readOnly = true)
    public void resendOtp(ResendOtpRequest req) {
        // Luôn trả thành công để không lộ email nào đã đăng ký.
        userRepository.findByEmail(req.email().trim().toLowerCase())
                .filter(u -> !u.isEmailVerified())
                .ifPresent(u -> issueOtp(u.getEmail()));
    }

    private Optional<User> findByIdentifier(String id) {
        return id.contains("@")
                ? userRepository.findByEmail(id.toLowerCase())
                : userRepository.findByPhone(id);
    }

    private void issueOtp(String email) {
        String otp = OtpUtil.generateNumericOtp(otpLength);
        otpService.save(email, passwordEncoder.encode(otp));
        emailService.sendOtp(email, otp);
    }

    private AuthResponse buildToken(User u, boolean rememberMe) {
        return new AuthResponse(jwtService.generate(u.getId(), rememberMe), SecurityConstants.TOKEN_TYPE,
                jwtService.ttl(rememberMe).toSeconds());
    }
}
