package com.hangrongreborn.backend.controller;

import com.hangrongreborn.backend.dto.LoginRequest;
import com.hangrongreborn.backend.dto.RegisterRequest;
import com.hangrongreborn.backend.model.User;
import com.hangrongreborn.backend.repository.UserRepository;
import com.hangrongreborn.backend.security.JwtUtil;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public String register(@RequestBody RegisterRequest request) {

        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            return "EXISTS";
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        userRepository.save(user);
        return "OK";
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginRequest request) {

        return userRepository.findByUsername(request.getUsername())
                .filter(u -> passwordEncoder.matches(
                        request.getPassword(),
                        u.getPassword()))
                .map(u -> JwtUtil.generateToken(u.getUsername()))
                .orElse("FAIL");
    }
}
