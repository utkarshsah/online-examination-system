package com.app.service.impl;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.app.entity.User;
import com.app.repository.UserRepository;
import com.app.request.LoginRequest;
import com.app.response.Response;
import com.app.service.UserService;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ✅ REGISTER USER
    @Override
    public Response registerUser(User user) {
        if (user == null
                || isBlank(user.getName())
                || isBlank(user.getEmail())
                || isBlank(user.getPassword())
                || isBlank(user.getRole())) {
            return new Response("FAIL", "All fields are required");
        }

        String email = user.getEmail().trim().toLowerCase();
        String role = user.getRole().trim().toUpperCase();

        if (!role.equals("ADMIN") && !role.equals("STUDENT")) {
            return new Response("FAIL", "Role must be ADMIN or STUDENT");
        }

        if (userRepository.existsByEmail(email)) {
            return new Response("FAIL", "Email already exists");
        }
        user.setEmail(email);
        user.setRole(role);
        user.setName(user.getName().trim());

        // 🔐 PASSWORD ENCODE
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        User savedUser = userRepository.save(user);
        return new Response("SUCCESS", savedUser);
    }

    // ✅ LOGIN USER
    @Override
    public Response loginUser(LoginRequest loginRequest) {
        if (loginRequest == null
                || isBlank(loginRequest.getEmail())
                || isBlank(loginRequest.getPassword())) {
            return new Response("FAIL", "Email and password are required");
        }

        String email = loginRequest.getEmail().trim().toLowerCase();

        Optional<User> optionalUser =
                userRepository.findByEmail(email);

        if (optionalUser.isEmpty()) {
            return new Response("FAIL", "Invalid Email or Password");
        }

        User user = optionalUser.get();

        // 🔐 PASSWORD MATCH (BCrypt)
        if (!passwordEncoder.matches(
                loginRequest.getPassword(),
                user.getPassword()
        )) {
            return new Response("FAIL", "Invalid Email or Password");
        }

        return new Response("SUCCESS", user);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
