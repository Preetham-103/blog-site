package com.blogsite.engagementservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NotificationRequest(
        @NotNull(message = "User ID is required") Long userId,
        @NotBlank(message = "Message must not be blank")
        @Size(max = 500, message = "Message must be at most 500 characters")
        String message
) {
}
