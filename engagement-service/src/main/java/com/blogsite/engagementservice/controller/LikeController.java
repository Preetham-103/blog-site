package com.blogsite.engagementservice.controller;

import com.blogsite.engagementservice.dto.LikeRequest;
import com.blogsite.engagementservice.dto.LikeResponse;
import com.blogsite.engagementservice.dto.LikeSummary;
import com.blogsite.engagementservice.service.LikeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/likes")
public class LikeController {

    private final LikeService likeService;

    public LikeController(LikeService likeService) {
        this.likeService = likeService;
    }

    @PostMapping
    public ResponseEntity<LikeResponse> addLike(@Valid @RequestBody LikeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(likeService.addLike(request));
    }

    @DeleteMapping
    public ResponseEntity<Map<String, String>> removeLike(@RequestParam Long userId, @RequestParam Long postId) {
        likeService.removeLike(userId, postId);
        return ResponseEntity.ok(Map.of("message", "Like removed"));
    }

    /** Like count for a post (and whether userId has liked it), used by the Blog Details page. */
    @GetMapping("/post/{postId}")
    public LikeSummary getSummary(@PathVariable Long postId, @RequestParam(required = false) Long userId) {
        return likeService.getSummary(postId, userId);
    }
}
