package com.api.service.impl;

import com.api.service.OtpService;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/** Lưu OTP trên Redis với TTL tự động hết hạn. */
@Service
public class RedisOtpService implements OtpService {
    private static final String FIELD_HASH = "hash";
    private static final String FIELD_ATTEMPTS = "attempts";

    private final StringRedisTemplate redisTemplate;
    private final String otpKeyPrefix;
    private final Duration otpTtl;

    public RedisOtpService(StringRedisTemplate redisTemplate,
                           @Value("${app.otp.redis-prefix}") String otpKeyPrefix,
                           @Value("${app.otp.expiration-minutes}") long otpExpirationMinutes) {
        this.redisTemplate = redisTemplate;
        this.otpKeyPrefix = otpKeyPrefix;
        this.otpTtl = Duration.ofMinutes(otpExpirationMinutes);
    }

    @Override
    public void save(String email, String otpHash) {
        String redisOtpKey = otpKeyPrefix + email;
        redisTemplate.opsForHash().putAll(redisOtpKey, Map.of(FIELD_HASH, otpHash, FIELD_ATTEMPTS, "0"));
        redisTemplate.expire(redisOtpKey, otpTtl);
    }

    @Override
    public Optional<OtpData> get(String email) {
        Map<Object, Object> storedOtpFields = redisTemplate.opsForHash().entries(otpKeyPrefix + email);
        if (storedOtpFields.isEmpty() || !storedOtpFields.containsKey(FIELD_HASH)) {
            return Optional.empty();
        }
        String otpHash = String.valueOf(storedOtpFields.get(FIELD_HASH));
        int failedAttempts = Integer.parseInt(String.valueOf(storedOtpFields.getOrDefault(FIELD_ATTEMPTS, "0")));
        return Optional.of(new OtpData(otpHash, failedAttempts));
    }

    @Override
    public void incrementAttempts(String email) {
        redisTemplate.opsForHash().increment(otpKeyPrefix + email, FIELD_ATTEMPTS, 1);
    }

    @Override
    public void delete(String email) {
        redisTemplate.delete(otpKeyPrefix + email);
    }
}
