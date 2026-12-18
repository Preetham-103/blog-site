package com.blogsite.engagementservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CommentRequest(
        @NotBlank(message = "Comment content must not be blank")
        @Size(max = 2000, message = "Comment must be at most 2000 characters")
        String content,
        @NotNull(message = "Author ID is required") Long authorId,
        String authorName,
        @NotNull(message = "Post ID is required") Long postId
) {
}
