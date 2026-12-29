package com.rainbowdev.expert.walletservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// BCrypt only uses the first 72 bytes, so longer passwords are rejected.
public record RegisterRequest(
        @NotNull @Pattern(regexp = "[A-Za-z0-9_-]{3,30}", message = "3-30 letters, digits, _ or -") String username,
        @NotNull @Size(min = 8, max = 72, message = "8-72 characters") String password) {
}
