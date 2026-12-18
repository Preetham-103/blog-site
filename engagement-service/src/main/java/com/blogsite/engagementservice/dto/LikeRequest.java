package com.blogsite.engagementservice.dto;

import jakarta.validation.constraints.NotNull;

public record LikeRequest(
        @NotNull(message = "User ID is required") Long userId,
        @NotNull(message = "Post ID is required") Long postId
) {
}
