package com.example.movies.moviemanagement.service;

import com.example.movies.moviemanagement.dto.AuthRequest;
import com.example.movies.moviemanagement.dto.AuthResponse;
import com.example.movies.moviemanagement.dto.ForgotPasswordOtpRequest;
import com.example.movies.moviemanagement.dto.ForgotPasswordResetRequest;
import com.example.movies.moviemanagement.dto.RegisterRequest;
import com.example.movies.moviemanagement.dto.UserResponse;

public interface AuthenticationService {
    AuthResponse login(AuthRequest request);
    AuthResponse register(RegisterRequest request);
    void sendForgotPasswordOtp(ForgotPasswordOtpRequest request);
    void forgotPassword(ForgotPasswordResetRequest request);
    UserResponse me(String username);
}
