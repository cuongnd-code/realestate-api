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
    public ServiceResult<AuthResponse> login(LoginRequest req) {
        Optional<User> opt = findByIdentifier(req.identifier().trim());
        if (opt.isEmpty() || !passwordEncoder.matches(req.password(), opt.get().getPasswordHash())) {
            return ServiceResult.fail(ErrorCode.BAD_CREDENTIALS);
        }
        User u = opt.get();
        // Chỉ kiểm tra xác thực SAU khi mật khẩu đúng; trả kèm email để FE chuyển sang màn hình lấy lại OTP.
        if (!u.isEmailVerified()) {
            return ServiceResult.fail(ErrorCode.ACCOUNT_NOT_VERIFIED, Map.of("email", u.getEmail()));
        }
        AuthResponse token = new AuthResponse(
                jwtService.generate(u.getId(), req.rememberMe()),
                SecurityConstants.TOKEN_TYPE,
                jwtService.ttl(req.rememberMe()).toSeconds());
        return ServiceResult.ok(token);
    }

    private Optional<User> findByIdentifier(String id) {
        return id.contains("@")
                ? userRepository.findByEmail(id.toLowerCase())
                : userRepository.findByPhone(id);
    }
}
