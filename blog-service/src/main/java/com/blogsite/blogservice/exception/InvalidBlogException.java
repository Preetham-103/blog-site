package com.blogsite.blogservice.exception;

public class InvalidBlogException extends RuntimeException {
    public InvalidBlogException(String message) {
        super(message);
    }
}
