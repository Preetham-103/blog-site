package com.blogsite.engagementservice.service;

import com.blogsite.engagementservice.dto.CommentRequest;
import com.blogsite.engagementservice.dto.CommentResponse;
import com.blogsite.engagementservice.entity.Comment;
import com.blogsite.engagementservice.exception.InvalidRequestException;
import com.blogsite.engagementservice.exception.ResourceNotFoundException;
import com.blogsite.engagementservice.exception.UnauthorizedActionException;
import com.blogsite.engagementservice.repository.CommentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommentService {

    private final CommentRepository commentRepository;

    public CommentService(CommentRepository commentRepository) {
        this.commentRepository = commentRepository;
    }

    @Transactional
    public CommentResponse addComment(CommentRequest request) {
        Comment comment = new Comment();
        comment.setContent(request.content().trim());
        comment.setAuthorId(request.authorId());
        comment.setAuthorName(request.authorName());
        comment.setPostId(request.postId());
        return CommentResponse.from(commentRepository.save(comment));
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> getCommentsForPost(Long postId) {
        return commentRepository.findByPostIdOrderByTimestampAsc(postId).stream()
                .map(CommentResponse::from)
                .toList();
    }

    @Transactional
    public CommentResponse editComment(Long commentId, Long authorId, String content) {
        if (content == null || content.isBlank()) {
            throw new InvalidRequestException("Comment content must not be blank");
        }
        Comment comment = findOwnedComment(commentId, authorId);
        comment.setContent(content.trim());
        return CommentResponse.from(commentRepository.save(comment));
    }

    @Transactional
    public void deleteComment(Long commentId, Long authorId) {
        commentRepository.delete(findOwnedComment(commentId, authorId));
    }

    /** Ownership check: only the comment's author may edit or delete it. */
    private Comment findOwnedComment(Long commentId, Long authorId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id " + commentId));
        if (!comment.getAuthorId().equals(authorId)) {
            throw new UnauthorizedActionException("You can modify only your own comments");
        }
        return comment;
    }
}
