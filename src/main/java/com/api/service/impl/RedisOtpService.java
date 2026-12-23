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

    private final StringRedisTemplate redis;
    private final String keyPrefix;
    private final Duration ttl;

    public RedisOtpService(StringRedisTemplate redis,
                           @Value("${app.otp.redis-prefix}") String keyPrefix,
                           @Value("${app.otp.expiration-minutes}") long otpMinutes) {
        this.redis = redis;
        this.keyPrefix = keyPrefix;
        this.ttl = Duration.ofMinutes(otpMinutes);
    }

    @Override
    public void save(String email, String otpHash) {
        String key = keyPrefix + email;
        redis.opsForHash().putAll(key, Map.of(FIELD_HASH, otpHash, FIELD_ATTEMPTS, "0"));
        redis.expire(key, ttl);
    }

    @Override
    public Optional<OtpData> get(String email) {
        Map<Object, Object> map = redis.opsForHash().entries(keyPrefix + email);
        if (map.isEmpty() || !map.containsKey(FIELD_HASH)) return Optional.empty();
        String hash = String.valueOf(map.get(FIELD_HASH));
        int attempts = Integer.parseInt(String.valueOf(map.getOrDefault(FIELD_ATTEMPTS, "0")));
        return Optional.of(new OtpData(hash, attempts));
    }

    @Override
    public void incrementAttempts(String email) {
        redis.opsForHash().increment(keyPrefix + email, FIELD_ATTEMPTS, 1);
    }

    @Override
    public void delete(String email) {
        redis.delete(keyPrefix + email);
    }
}
