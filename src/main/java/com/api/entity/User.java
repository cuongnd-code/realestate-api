package com.api.entity;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

/** Thực thể người dùng (chỉ đọc qua getter, khởi tạo qua Builder, có ràng buộc validate). */
@Getter
@SuperBuilder
public class User extends BaseEntity {

    @Size(max = 100)
    private final String fullName;

    @NotBlank(message = "{validation.required}")
    @Email(message = "{validation.email.invalid}")
    @Size(max = 255)
    private final String email;

    @Pattern(regexp = "^(0|\\+84)\\d{9}$", message = "{validation.phone.invalid}")
    private final String phone;

    @NotBlank(message = "{validation.required}")
    private final String passwordHash;

    private final boolean emailVerified;
}
