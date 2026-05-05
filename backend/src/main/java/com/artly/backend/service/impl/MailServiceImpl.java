package com.artly.backend.service.impl;

import com.artly.backend.model.entity.User;
import com.artly.backend.service.MailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class MailServiceImpl implements MailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Async
    @Override
    public void sendWelcomeEmail(User user) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(user.getEmail());
            helper.setSubject("Chào mừng bạn đến với Artly - Cộng đồng Nghệ thuật Sáng tạo!");

            String verificationLink = "http://localhost:8080/api/v1/auth/verify?token=" + user.getVerificationToken();

            String htmlContent = "<html>" +
                    "<body style='font-family: Arial, sans-serif; line-height: 1.6; color: #333;'>" +
                    "<div style='max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #eee; border-radius: 10px;'>" +
                    "<h2 style='color: #5B8CFF;'>Chào mừng @" + user.getUsername() + "!</h2>" +
                    "<p>Cảm ơn bạn đã gia nhập <b>Artly</b>. Để bắt đầu sử dụng tài khoản, vui lòng xác thực địa chỉ email của bạn bằng cách nhấn vào nút bên dưới:</p>" +
                    "<div style='text-align: center; margin: 30px 0;'>" +
                    "<a href='" + verificationLink + "' style='background-color: #5B8CFF; color: white; padding: 15px 30px; text-decoration: none; border-radius: 8px; font-weight: bold; font-size: 16px;'>Xác thực tài khoản ngay</a>" +
                    "</div>" +
                    "<p>Sau khi xác thực, bạn có thể:</p>" +
                    "<ul>" +
                    "<li>Khám phá hàng ngàn tác phẩm nghệ thuật độc đáo.</li>" +
                    "<li>Chia sẻ tác phẩm của chính mình với cộng đồng.</li>" +
                    "<li>Kết nối với các họa sĩ chuyên nghiệp.</li>" +
                    "</ul>" +
                    "<p>Hãy bắt đầu hành trình của bạn ngay bây giờ!</p>" +
                    "<p style='margin-top: 30px; font-size: 0.8em; color: #777;'>Nếu nút trên không hoạt động, bạn có thể copy link sau dán vào trình duyệt: <br>" + verificationLink + "</p>" +
                    "</div>" +
                    "</body>" +
                    "</html>";

            helper.setText(htmlContent, true);
            mailSender.send(message);
            log.info("Welcome email sent successfully to: {}", user.getEmail());
        } catch (MessagingException e) {
            log.error("Failed to send welcome email to {}: {}", user.getEmail(), e.getMessage());
        }
    }

    @Async
    @Override
    public void sendSimpleMessage(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            mailSender.send(message);
            log.info("Simple email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send simple email to {}: {}", to, e.getMessage());
        }
    }

  
}
