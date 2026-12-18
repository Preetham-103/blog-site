package com.blogsite.blogservice.controller;

import com.blogsite.blogservice.dto.BlogResponse;
import com.blogsite.blogservice.dto.CreateBlogRequest;
import com.blogsite.blogservice.service.BlogService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/blogs")
public class BlogController {

    private final BlogService blogService;

    public BlogController(BlogService blogService) {
        this.blogService = blogService;
    }

    @PostMapping
    public ResponseEntity<BlogResponse> createBlog(@Valid @RequestBody CreateBlogRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(blogService.createBlog(request));
    }

    @GetMapping("/user/{userId}")
    public List<BlogResponse> getBlogsByUser(@PathVariable Long userId) {
        return blogService.getBlogsByUser(userId);
    }

    /** Search with optional category and date (ISO yyyy-MM-dd). No filters returns all blogs. */
    @GetMapping("/search")
    public List<BlogResponse> searchBlogs(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return blogService.searchBlogs(category, date);
    }

    /** Single blog, used by the Blog Details page. */
    @GetMapping("/{blogId}")
    public BlogResponse getBlog(@PathVariable Long blogId) {
        return blogService.getBlogById(blogId);
    }

    @DeleteMapping("/{blogId}/user/{userId}")
    public ResponseEntity<Map<String, String>> deleteBlog(@PathVariable Long blogId, @PathVariable Long userId) {
        blogService.deleteBlog(blogId, userId);
        return ResponseEntity.ok(Map.of("message", "Blog deleted successfully"));
    }
}
