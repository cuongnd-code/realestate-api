package com.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/** Thực thể người dùng (chỉ đọc qua getter, khởi tạo qua Builder, có ràng buộc validate). */
@Getter
@SuperBuilder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "users")
public class User extends BaseEntity {

    @Size(max = 100)
    @Column(name = "full_name", length = 100)
    private String fullName;

    @NotBlank(message = "{validation.required}")
    @Email(message = "{validation.email.invalid}")
    @Size(max = 255)
    @Column(nullable = false, unique = true)
    private String email;

    @Pattern(regexp = "^(0|\\+84)\\d{9}$", message = "{validation.phone.invalid}")
    @Column(length = 20, unique = true)
    private String phone;

    @NotBlank(message = "{validation.required}")
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(name = "email_verified", nullable = false)
    private boolean emailVerified;
}
