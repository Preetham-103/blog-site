package com.blogsite.engagementservice.dto;

/** Like count for a post, and whether the given user has liked it. */
public record LikeSummary(Long postId, long likeCount, boolean likedByUser) {
}
