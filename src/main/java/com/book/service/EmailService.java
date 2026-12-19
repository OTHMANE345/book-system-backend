package com.book.service;

public interface EmailService {
    void sendOtpEmail(String toEmail, String otpCode);
}