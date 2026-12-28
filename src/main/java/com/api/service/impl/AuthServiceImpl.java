package com.api.service.impl;

import com.api.constant.SecurityConstants;
import com.api.dto.request.LoginRequest;
import com.api.dto.response.AuthResponse;
import com.api.dto.response.ServiceResult;
import com.api.entity.User;
import com.api.exception.ErrorCode;
import com.api.repository.UserRepository;
import com.api.security.JwtService;
import com.api.service.AuthService;
import java.util.Map;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional(readOnly = true)
    public ServiceResult<AuthResponse> login(LoginRequest loginRequest) {
        Optional<User> existingUserOpt = findUserByLoginIdentifier(loginRequest.identifier().trim());
        if (existingUserOpt.isEmpty()
                || !passwordEncoder.matches(loginRequest.password(), existingUserOpt.get().getPasswordHash())) {
            return ServiceResult.fail(ErrorCode.BAD_CREDENTIALS);
        }
        User authenticatedUser = existingUserOpt.get();
        // Chỉ kiểm tra xác thực SAU khi mật khẩu đúng; trả kèm email để FE chuyển sang màn hình lấy lại OTP.
        if (!authenticatedUser.isEmailVerified()) {
            return ServiceResult.fail(ErrorCode.ACCOUNT_NOT_VERIFIED, Map.of("email", authenticatedUser.getEmail()));
        }
        AuthResponse authTokenResponse = new AuthResponse(
                jwtService.generate(authenticatedUser.getId(), loginRequest.rememberMe()),
                SecurityConstants.TOKEN_TYPE,
                jwtService.ttl(loginRequest.rememberMe()).toSeconds());
        return ServiceResult.ok(authTokenResponse);
    }

    private Optional<User> findUserByLoginIdentifier(String loginIdentifier) {
        return loginIdentifier.contains("@")
                ? userRepository.findByEmailAndDeletedFalse(loginIdentifier.toLowerCase())
                : userRepository.findByPhoneAndDeletedFalse(loginIdentifier);
    }
}
