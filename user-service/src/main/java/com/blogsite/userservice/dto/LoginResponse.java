package com.blogsite.userservice.dto;

/** Safe user information: the password is never returned. */
public record LoginResponse(Long userId, String username, String email, String message) {
}
