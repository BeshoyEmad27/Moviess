package com.example.movies.moviemanagement.service.impl;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import com.example.movies.moviemanagement.config.JwtService;
import com.example.movies.moviemanagement.dto.AuthRequest;
import com.example.movies.moviemanagement.dto.AuthResponse;
import com.example.movies.moviemanagement.dto.ForgotPasswordOtpRequest;
import com.example.movies.moviemanagement.dto.ForgotPasswordResetRequest;
import com.example.movies.moviemanagement.dto.RegisterRequest;
import com.example.movies.moviemanagement.dto.UserResponse;
import com.example.movies.moviemanagement.entity.Role;
import com.example.movies.moviemanagement.entity.User;
import com.example.movies.moviemanagement.repository.UserRepository;
import com.example.movies.moviemanagement.service.AuthenticationService;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final JavaMailSender mailSender;
    //hash function for password
    private final Map<String, OtpData> resetOtpByEmail = new ConcurrentHashMap<>();

    public AuthenticationServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            JavaMailSender mailSender) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.mailSender = mailSender;
    }

    @Override
    public AuthResponse login(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        return buildAuthResponse(user);
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);

        User saved = userRepository.save(user);
        return buildAuthResponse(saved);
    }

    @Override
    public void sendForgotPasswordOtp(ForgotPasswordOtpRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("No user found with this email"));

        String otp = String.format("%06d", ThreadLocalRandom.current().nextInt(0, 1_000_000));
        resetOtpByEmail.put(user.getEmail(), new OtpData(otp, Instant.now().plusSeconds(300)));

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("CineVault password reset OTP");
        message.setText("Your OTP is: " + otp + "\nThis code expires in 5 minutes.");
        mailSender.send(message);
    }

    @Override
    public void forgotPassword(ForgotPasswordResetRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("No user found with this email"));

        OtpData otpData = resetOtpByEmail.get(user.getEmail());
        if (otpData == null || Instant.now().isAfter(otpData.expiresAt())) {
            throw new IllegalArgumentException("OTP expired or not requested");
        }
        if (!otpData.code().equals(request.otp())) {
            throw new IllegalArgumentException("Invalid OTP");
        }

        // BCrypt already embeds a random salt in each hash, so no manual salt column is needed.
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        resetOtpByEmail.remove(user.getEmail());
    }

    @Override
    public UserResponse me(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return toUserResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        String token = jwtService.generateToken(user.getUsername());
        return new AuthResponse(token, toUserResponse(user));
    }

    private UserResponse toUserResponse(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole().name());
    }

    private record OtpData(String code, Instant expiresAt) {

    }
}
