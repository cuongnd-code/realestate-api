package com.api.dto.request;

import jakarta.validation.constraints.*;

public record ResendOtpRequest(@NotBlank(message = "{validation.required}") @Email(message = "{validation.email.invalid}") String email) {}
