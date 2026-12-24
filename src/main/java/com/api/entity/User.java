package com.api.entity;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

/** Thực thể người dùng (chỉ đọc qua getter, khởi tạo qua Builder, không mở setter công khai). */
@Getter
@SuperBuilder
public class User extends BaseEntity {
    private final String fullName;
    private final String email;
    private final String phone;
    private final String passwordHash;
    private final boolean emailVerified;
}
