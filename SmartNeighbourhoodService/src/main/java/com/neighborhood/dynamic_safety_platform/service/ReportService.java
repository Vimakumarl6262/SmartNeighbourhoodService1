package com.neighborhood.dynamic_safety_platform.service;

import com.neighborhood.dynamic_safety_platform.Model.Report;
import com.neighborhood.dynamic_safety_platform.Model.User;
import com.neighborhood.dynamic_safety_platform.repository.ReportRepository;
import com.neighborhood.dynamic_safety_platform.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class ReportService {

    @Autowired
    private ReportRepository reportRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    // This value will be read from application.properties
    @Value("${file.upload-dir}")
    private String uploadDir;

    public void saveReport(String title, String description, MultipartFile photo, String username) throws IOException {
        User user = userRepository.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("User not found"));

        Report newReport = new Report();
        newReport.setTitle(title);
        newReport.setDescription(description);
        newReport.setCreatedDate(LocalDateTime.now());
        newReport.setUser(user);
        
        if (photo != null && !photo.isEmpty()) {
            String fileName = UUID.randomUUID().toString() + "_" + photo.getOriginalFilename();
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            Files.copy(photo.getInputStream(), uploadPath.resolve(fileName));
            newReport.setMediaPath(fileName);
        }

        // TODO: AI-powered analysis will be integrated here
        // For now, setting a default category and urgency
        newReport.setAiCategory("Unclassified");
        newReport.setUrgencyScore(0);
        
        reportRepository.save(newReport);
    }
}