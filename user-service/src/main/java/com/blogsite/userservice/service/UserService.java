package com.blogsite.userservice.service;

import com.blogsite.userservice.dto.LoginRequest;
import com.blogsite.userservice.dto.LoginResponse;
import com.blogsite.userservice.dto.RegisterRequest;
import com.blogsite.userservice.dto.RegisterResponse;
import com.blogsite.userservice.entity.User;
import com.blogsite.userservice.exception.InvalidCredentialsException;
import com.blogsite.userservice.exception.UserAlreadyExistsException;
import com.blogsite.userservice.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        String username = request.username().trim();

        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException("Email is already registered");
        }
        // Login is by username, so usernames must be unique too.
        if (userRepository.existsByUsername(username)) {
            throw new UserAlreadyExistsException("Username is already taken");
        }

        String encodedPassword = passwordEncoder.encode(request.password());
        User saved = userRepository.save(new User(username, email, encodedPassword));

        return new RegisterResponse(saved.getUserId(), saved.getUsername(), saved.getEmail(),
                "User registered successfully");
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username().trim())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid username or password"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid username or password");
        }

        return new LoginResponse(user.getUserId(), user.getUsername(), user.getEmail(), "Login successful");
    }
}
