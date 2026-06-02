package com.kantus.kantusbackend.security.passwordreset.service;

public interface IEmailService {
    void sendPasswordResetCode(String toEmail, String recipientName, String code);
}
