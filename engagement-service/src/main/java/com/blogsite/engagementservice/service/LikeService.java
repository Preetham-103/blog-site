package com.blogsite.engagementservice.service;

import com.blogsite.engagementservice.dto.LikeRequest;
import com.blogsite.engagementservice.dto.LikeResponse;
import com.blogsite.engagementservice.dto.LikeSummary;
import com.blogsite.engagementservice.entity.Like;
import com.blogsite.engagementservice.exception.DuplicateLikeException;
import com.blogsite.engagementservice.exception.ResourceNotFoundException;
import com.blogsite.engagementservice.repository.LikeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LikeService {

    private final LikeRepository likeRepository;

    public LikeService(LikeRepository likeRepository) {
        this.likeRepository = likeRepository;
    }

    @Transactional
    public LikeResponse addLike(LikeRequest request) {
        if (likeRepository.existsByUserIdAndPostId(request.userId(), request.postId())) {
            throw new DuplicateLikeException("User has already liked this post");
        }
        return LikeResponse.from(likeRepository.save(new Like(request.userId(), request.postId())));
    }

    @Transactional
    public void removeLike(Long userId, Long postId) {
        Like like = likeRepository.findByUserIdAndPostId(userId, postId)
                .orElseThrow(() -> new ResourceNotFoundException("Like not found for this user and post"));
        likeRepository.delete(like);
    }

    @Transactional(readOnly = true)
    public LikeSummary getSummary(Long postId, Long userId) {
        long count = likeRepository.countByPostId(postId);
        boolean liked = userId != null && likeRepository.existsByUserIdAndPostId(userId, postId);
        return new LikeSummary(postId, count, liked);
    }
}
