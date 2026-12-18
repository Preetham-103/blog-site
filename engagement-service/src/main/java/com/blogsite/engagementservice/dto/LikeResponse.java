package com.blogsite.engagementservice.dto;

import com.blogsite.engagementservice.entity.Like;
import java.time.LocalDateTime;

public record LikeResponse(Long likeId, Long userId, Long postId, LocalDateTime createdAt) {

    public static LikeResponse from(Like like) {
        return new LikeResponse(like.getLikeId(), like.getUserId(), like.getPostId(), like.getCreatedAt());
    }
}
