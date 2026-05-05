package com.artly.backend.service;

import com.artly.backend.model.entity.User;

public interface MailService {
    void sendWelcomeEmail(User user);
    void sendSimpleMessage(String to, String subject, String text);
}
