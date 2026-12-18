package com.blogsite.blogservice.repository;

import com.blogsite.blogservice.entity.Blog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BlogRepository extends JpaRepository<Blog, Long> {

    List<Blog> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Blog> findAllByOrderByCreatedAtDesc();

    List<Blog> findByCategoryContainingIgnoreCaseOrderByCreatedAtDesc(String category);

    List<Blog> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime start, LocalDateTime end);

    List<Blog> findByCategoryContainingIgnoreCaseAndCreatedAtBetweenOrderByCreatedAtDesc(
            String category, LocalDateTime start, LocalDateTime end);
}
