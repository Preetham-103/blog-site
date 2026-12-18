package com.blogsite.blogservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateBlogRequest(

        @NotBlank(message = "Blog name is required")
        @Size(min = 20, message = "Blog name must be at least 20 characters")
        String blogName,

        @NotBlank(message = "Category is required")
        @Size(min = 20, message = "Category must be at least 20 characters")
        String category,

        /* The 1,000-word rule is checked in BlogService (word count, not characters). */
        @NotBlank(message = "Article is required")
        String article,

        String authorName,

        @NotNull(message = "User ID is required")
        Long userId
) {
}
