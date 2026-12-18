package com.blogsite.blogservice.service;

import com.blogsite.blogservice.dto.BlogResponse;
import com.blogsite.blogservice.dto.CreateBlogRequest;
import com.blogsite.blogservice.entity.Blog;
import com.blogsite.blogservice.exception.BlogNotFoundException;
import com.blogsite.blogservice.exception.InvalidBlogException;
import com.blogsite.blogservice.exception.UnauthorizedActionException;
import com.blogsite.blogservice.repository.BlogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BlogService {

    public static final int MIN_NAME_LENGTH = 20;
    public static final int MIN_CATEGORY_LENGTH = 20;
    public static final int MIN_ARTICLE_WORDS = 1000;

    private final BlogRepository blogRepository;

    public BlogService(BlogRepository blogRepository) {
        this.blogRepository = blogRepository;
    }

    @Transactional
    public BlogResponse createBlog(CreateBlogRequest request) {
        String blogName = request.blogName().trim();
        String category = request.category().trim();
        String article = request.article().trim();

        // Re-check after trimming, so whitespace padding cannot satisfy the length rules.
        if (blogName.length() < MIN_NAME_LENGTH) {
            throw new InvalidBlogException("Blog name must be at least " + MIN_NAME_LENGTH + " characters");
        }
        if (category.length() < MIN_CATEGORY_LENGTH) {
            throw new InvalidBlogException("Category must be at least " + MIN_CATEGORY_LENGTH + " characters");
        }
        int words = countWords(article);
        if (words < MIN_ARTICLE_WORDS) {
            throw new InvalidBlogException("Article must contain at least " + MIN_ARTICLE_WORDS
                    + " words (currently " + words + ")");
        }

        Blog blog = new Blog();
        blog.setBlogName(blogName);
        blog.setCategory(category);
        blog.setArticle(article);
        blog.setAuthorName(request.authorName());
        blog.setUserId(request.userId());
        // createdAt is generated automatically in Blog.@PrePersist
        return BlogResponse.from(blogRepository.save(blog));
    }

    @Transactional(readOnly = true)
    public BlogResponse getBlogById(Long blogId) {
        return BlogResponse.from(findBlog(blogId));
    }

    @Transactional(readOnly = true)
    public List<BlogResponse> getBlogsByUser(Long userId) {
        return blogRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(BlogResponse::from)
                .toList();
    }

    /**
     * Search with optional filters: category only, date only, both, or neither (returns all blogs).
     */
    @Transactional(readOnly = true)
    public List<BlogResponse> searchBlogs(String category, LocalDate date) {
        boolean hasCategory = category != null && !category.isBlank();
        List<Blog> blogs;

        if (hasCategory && date != null) {
            blogs = blogRepository.findByCategoryContainingIgnoreCaseAndCreatedAtBetweenOrderByCreatedAtDesc(
                    category.trim(), startOf(date), endOf(date));
        } else if (hasCategory) {
            blogs = blogRepository.findByCategoryContainingIgnoreCaseOrderByCreatedAtDesc(category.trim());
        } else if (date != null) {
            blogs = blogRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(startOf(date), endOf(date));
        } else {
            blogs = blogRepository.findAllByOrderByCreatedAtDesc();
        }
        return blogs.stream().map(BlogResponse::from).toList();
    }

    @Transactional
    public void deleteBlog(Long blogId, Long userId) {
        Blog blog = findBlog(blogId);
        // Ownership check: only the user who created the blog may delete it.
        if (!blog.getUserId().equals(userId)) {
            throw new UnauthorizedActionException("You can delete only your own blogs");
        }
        blogRepository.delete(blog);
    }

    private Blog findBlog(Long blogId) {
        return blogRepository.findById(blogId)
                .orElseThrow(() -> new BlogNotFoundException("Blog not found with id " + blogId));
    }

    static int countWords(String text) {
        String trimmed = text == null ? "" : text.trim();
        return trimmed.isEmpty() ? 0 : trimmed.split("\\s+").length;
    }

    private static LocalDateTime startOf(LocalDate date) {
        return date.atStartOfDay();
    }

    private static LocalDateTime endOf(LocalDate date) {
        return date.plusDays(1).atStartOfDay().minusNanos(1);
    }
}
