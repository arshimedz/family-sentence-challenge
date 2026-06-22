package com.family.challenge.service;

import com.family.challenge.dto.LoginRequest;
import com.family.challenge.dto.RegisterRequest;
import com.family.challenge.dto.UserResponse;
import com.family.challenge.entity.User;
import com.family.challenge.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public UserResponse register(RegisterRequest request) {
        if (request.getUsername() == null || request.getUsername().isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username is already taken");
        }

        User user = new User(request.getUsername(), request.getPassword());
        User saved = userRepository.save(user);
        return new UserResponse(saved.getId(), saved.getUsername());
    }

    public UserResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        if (!user.getPassword().equals(request.getPassword())) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        return new UserResponse(user.getId(), user.getUsername());
    }
}
