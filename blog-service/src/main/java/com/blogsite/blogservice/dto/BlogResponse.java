package com.blogsite.blogservice.dto;

import com.blogsite.blogservice.entity.Blog;
import java.time.LocalDateTime;

public record BlogResponse(Long blogId, String blogName, String category, String article,
                           String authorName, Long userId, LocalDateTime createdAt) {

    public static BlogResponse from(Blog blog) {
        return new BlogResponse(blog.getBlogId(), blog.getBlogName(), blog.getCategory(), blog.getArticle(),
                blog.getAuthorName(), blog.getUserId(), blog.getCreatedAt());
    }
}
