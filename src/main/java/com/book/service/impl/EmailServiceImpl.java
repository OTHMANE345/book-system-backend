package com.book.service.impl;

import com.book.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Async
    @Override
    public void sendOtpEmail(String toEmail, String otpCode) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                    message,
                    MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                    StandardCharsets.UTF_8.name()
            );

            helper.setTo(toEmail);
            helper.setSubject("Votre code de validation - CookBook");
            helper.setFrom("no-reply@cookbook.com");
            helper.setText(buildTemplate(otpCode), true);

            mailSender.send(message);
            log.info("Email OTP envoyé avec succès à : {}", toEmail);
        } catch (MessagingException e) {
            log.error("Échec de l'envoi de l'OTP à {}", toEmail, e);
        }
    }

    private String buildTemplate(String otp) {
        return """
            <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 25px; border: 1px solid #E5E7EB; border-radius: 12px; background-color: #ffffff;">
                <h2 style="color: #111827; text-align: center; margin-bottom: 8px;">Vérification de compte</h2>
                <p style="color: #4B5563; font-size: 15px; text-align: center; margin-top: 0;">
                    Utilisez le code de confirmation suivant pour finaliser votre inscription :
                </p>
                <div style="text-align: center; margin: 32px 0;">
                    <span style="font-size: 36px; font-weight: 800; letter-spacing: 8px; color: #4F46E5; background: #EEF2FF; padding: 14px 28px; border-radius: 8px; display: inline-block;">
                        %s
                    </span>
                </div>
                <p style="color: #6B7280; font-size: 13px; text-align: center;">
                    Ce code expirera dans <strong>10 minutes</strong>.
                </p>
                <hr style="border: none; border-top: 1px solid #F3F4F6; margin: 24px 0;" />
                <p style="color: #9CA3AF; font-size: 11px; text-align: center; margin: 0;">
                    Si vous n'êtes pas à l'origine de cette demande, vous pouvez ignorer cet email.
                </p>
            </div>
            """.formatted(otp);
    }
}