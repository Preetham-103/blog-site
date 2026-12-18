package com.blogsite.engagementservice.controller;

import com.blogsite.engagementservice.dto.CommentRequest;
import com.blogsite.engagementservice.dto.CommentResponse;
import com.blogsite.engagementservice.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    public ResponseEntity<CommentResponse> addComment(@Valid @RequestBody CommentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(commentService.addComment(request));
    }

    @GetMapping("/post/{postId}")
    public List<CommentResponse> getComments(@PathVariable Long postId) {
        return commentService.getCommentsForPost(postId);
    }

    @PutMapping("/{commentId}")
    public CommentResponse editComment(@PathVariable Long commentId,
                                       @RequestParam Long authorId,
                                       @RequestParam String content) {
        return commentService.editComment(commentId, authorId, content);
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<Map<String, String>> deleteComment(@PathVariable Long commentId,
                                                             @RequestParam Long authorId) {
        commentService.deleteComment(commentId, authorId);
        return ResponseEntity.ok(Map.of("message", "Comment deleted"));
    }
}
