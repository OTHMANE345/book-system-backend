package com.book.service;

import com.book.common.response.StandardResponse;
import com.book.dto.auth.*;

public interface AuthService {
    StandardResponse<String> register(RegisterRequest request);
    StandardResponse<AuthResponse> verifyOtp(VerifyOtpRequest request);
    StandardResponse<String> resendOtp(ResendOtpRequest request);
    StandardResponse<AuthResponse> login(LoginRequest request);
}