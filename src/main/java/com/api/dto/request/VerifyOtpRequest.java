package com.api.dto.request;

import jakarta.validation.constraints.*;

public record VerifyOtpRequest(
        @NotBlank(message = "{validation.required}") @Email(message = "{validation.email.invalid}") String email,
        @NotBlank(message = "{validation.required}")
        @Pattern(regexp = "^\\d{6}$", message = "{validation.otp.format}") String otp) {}
