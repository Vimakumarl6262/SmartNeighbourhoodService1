package com.neighborhood.dynamic_safety_platform.service;

import com.neighborhood.dynamic_safety_platform.Model.Complaint;
import com.neighborhood.dynamic_safety_platform.Model.Report;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    private static final String BASE_URL = "http://localhost:8080/";

    // =========================================================
    // ✅ COMPLAINT EMAIL (IMAGE + VIDEO LINK)
    // =========================================================
    public void sendComplaintEmail(Complaint c) {

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo("vk7889032@gmail.com");
            helper.setSubject("🚨 New Complaint - " + c.getComplaintType());

            StringBuilder body = new StringBuilder();

            body.append("""
                <h2>New Complaint Submitted</h2>
                <p><b>Name:</b> %s</p>
                <p><b>Problem:</b> %s</p>
                <p><b>Type:</b> %s</p>
                <p><b>Address:</b> %s</p>
                <p><b>Status:</b> %s</p>
                <p><b>Location:</b> %s , %s</p>
                """.formatted(
                    c.getName(),
                    c.getProblem(),
                    c.getComplaintType(),
                    c.getAddress(),
                    c.getStatus(),
                    c.getLatitude(),
                    c.getLongitude()
                ));

            // 📸 IMAGE LINK
            if (c.getImagePath() != null && !c.getImagePath().isBlank()) {
                body.append("""
                    <p>📸 <a href="%s%s" target="_blank">
                    View Image</a></p>
                """.formatted(BASE_URL, c.getImagePath()));
            }

            // 🎥 VIDEO LINK
            if (c.getVideoPath() != null && !c.getVideoPath().isBlank()) {
                body.append("""
                    <p>🎥 <a href="%s%s" target="_blank">
                    Download Video</a></p>
                """.formatted(BASE_URL, c.getVideoPath()));
            }

            helper.setText(body.toString(), true);
            mailSender.send(message);

            System.out.println("✅ Complaint email sent successfully");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =========================================================
    // ✅ REPORT EMAIL (IMAGE + VIDEO LINK FIXED)
    // =========================================================
    public void sendReportEmail(Report r) {

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo("vk7889032@gmail.com");
            helper.setSubject("🚨 New Emergency Report - " + r.getComplaintType());

            StringBuilder body = new StringBuilder();

            body.append("""
                <h2>New Emergency Report</h2>
                <p><b>Title:</b> %s</p>
                <p><b>Description:</b> %s</p>
                <p><b>Type:</b> %s</p>
                <p><b>Priority:</b> %s</p>
                <p><b>Address:</b> %s</p>
                """.formatted(
                    r.getTitle(),
                    r.getDescription(),
                    r.getComplaintType(),
                    r.getPriority(),
                    r.getAddress()
                ));

            // 📸 PHOTO LINK
            if (r.getPhotoName() != null && !r.getPhotoName().isBlank()) {
                body.append("""
                    <p>📸 <a href="%suploads/%s" target="_blank">
                    View Image</a></p>
                """.formatted(BASE_URL, r.getPhotoName()));
            }

            // 🎥 VIDEO LINK
            if (r.getVideoName() != null && !r.getVideoName().isBlank()) {
                body.append("""
                    <p>🎥 <a href="%suploads/%s" target="_blank">
                    Download Video</a></p>
                """.formatted(BASE_URL, r.getVideoName()));
            }

            helper.setText(body.toString(), true);
            mailSender.send(message);

            System.out.println("✅ Report email sent successfully");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
