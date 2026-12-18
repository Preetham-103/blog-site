package com.blogsite.blogservice.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Implementation class for the "BlogPost" concept in the case-study UML.
 */
@Entity
@Table(name = "blogs")
public class Blog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long blogId;

    @Column(nullable = false)
    private String blogName;

    @Column(nullable = false)
    private String category;

    @Lob
    @Column(nullable = false)
    private String article;

    private String authorName;

    /** Owner of the blog (User Service user ID). */
    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getBlogId() { return blogId; }
    public void setBlogId(Long blogId) { this.blogId = blogId; }
    public String getBlogName() { return blogName; }
    public void setBlogName(String blogName) { this.blogName = blogName; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getArticle() { return article; }
    public void setArticle(String article) { this.article = article; }
    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
