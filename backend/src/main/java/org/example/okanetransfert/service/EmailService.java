package org.example.okanetransfert.service;

public interface EmailService {

    void sendVerificationEmail(String to, String verificationLink);
}