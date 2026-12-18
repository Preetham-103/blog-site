package com.blogsite.engagementservice.dto;

import com.blogsite.engagementservice.entity.Comment;
import java.time.LocalDateTime;

public record CommentResponse(Long commentId, String content, Long authorId, String authorName,
                              Long postId, LocalDateTime timestamp) {

    public static CommentResponse from(Comment c) {
        return new CommentResponse(c.getCommentId(), c.getContent(), c.getAuthorId(), c.getAuthorName(),
                c.getPostId(), c.getTimestamp());
    }
}
