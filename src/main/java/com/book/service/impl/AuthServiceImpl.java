package com.book.service.impl;

import com.book.common.response.StandardResponse;
import com.book.dto.auth.*;
import com.book.exception.AccountAlreadyVerifiedException;
import com.book.exception.EmailAlreadyUsedException;
import com.book.exception.InvalidOtpException;
import com.book.exception.ResourceNotFoundException;
import com.book.model.domain.Role;
import com.book.model.domain.User;
import com.book.repository.UserRepository;
import com.book.service.AuthService;
import com.book.service.EmailService;
import com.book.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final EmailService emailService;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Value("${application.security.otp.expiration-minutes:10}")
    private long otpExpirationMinutes;

    @Override
    @Transactional
    public StandardResponse<String> register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException(email);
        }

        String otp = generateOtpCode();

        User user = User.builder()
                .fullName(request.fullName().trim())
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .role(Role.ROLE_USER)
                .enabled(false)
                .otpCode(otp)
                .otpExpiration(LocalDateTime.now().plusMinutes(otpExpirationMinutes))
                .build();

        userRepository.save(user);

        // Envoi asynchrone du mail
        emailService.sendOtpEmail(user.getEmail(), otp);

        return new StandardResponse<>(
                null,
                true,
                "Inscription réussie. Veuillez saisir le code OTP envoyé par email.",
                null,
                HttpStatus.CREATED
        );
    }

    @Override
    @Transactional
    public StandardResponse<AuthResponse> verifyOtp(VerifyOtpRequest request) {
        User user = findUserByEmail(request.email());

        if (user.isEnabled()) {
            throw new AccountAlreadyVerifiedException();
        }

        if (user.getOtpCode() == null || !user.getOtpCode().equals(request.otpCode())) {
            throw new InvalidOtpException("Le code OTP est incorrect.");
        }

        if (user.getOtpExpiration().isBefore(LocalDateTime.now())) {
            throw new InvalidOtpException("Le code OTP a expiré. Veuillez en demander un nouveau.");
        }

        user.setEnabled(true);
        user.setOtpCode(null);
        user.setOtpExpiration(null);
        userRepository.save(user);

        String jwtToken = jwtService.generateToken(user);
        AuthResponse authResponse = new AuthResponse(
                jwtToken,
                user.getEmail(),
                user.getFullName(),
                user.getRole().name()
        );

        return new StandardResponse<>(authResponse, true, "Compte vérifié avec succès.", null, HttpStatus.OK);
    }

    @Override
    @Transactional
    public StandardResponse<String> resendOtp(ResendOtpRequest request) {
        User user = findUserByEmail(request.email());

        if (user.isEnabled()) {
            throw new AccountAlreadyVerifiedException();
        }

        String newOtp = generateOtpCode();
        user.setOtpCode(newOtp);
        user.setOtpExpiration(LocalDateTime.now().plusMinutes(otpExpirationMinutes));
        userRepository.save(user);

        emailService.sendOtpEmail(user.getEmail(), newOtp);

        return new StandardResponse<>(null, true, "Un nouveau code OTP vous a été envoyé.", null, HttpStatus.OK);
    }

    @Override
    public StandardResponse<AuthResponse> login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Identifiants invalides"));

        String jwtToken = jwtService.generateToken(user);
        AuthResponse authResponse = new AuthResponse(
                jwtToken,
                user.getEmail(),
                user.getFullName(),
                user.getRole().name()
        );

        return new StandardResponse<>(authResponse, true, "Connexion réussie.", null, HttpStatus.OK);
    }

    private User findUserByEmail(String rawEmail) {
        return userRepository.findByEmail(normalizeEmail(rawEmail))
                .orElseThrow(() -> new ResourceNotFoundException("Aucun compte associé à cet email."));
    }

    private static String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    private String generateOtpCode() {
        int code = 100000 + SECURE_RANDOM.nextInt(900000);
        return String.valueOf(code);
    }
}