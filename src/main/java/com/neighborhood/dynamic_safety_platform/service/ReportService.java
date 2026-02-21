package com.neighborhood.dynamic_safety_platform.service;

import com.neighborhood.dynamic_safety_platform.Model.Report;
import com.neighborhood.dynamic_safety_platform.Model.Complaint;
import com.neighborhood.dynamic_safety_platform.Model.User;
import com.neighborhood.dynamic_safety_platform.repository.ReportRepository;
import com.neighborhood.dynamic_safety_platform.repository.ComplaintRepository;
import com.neighborhood.dynamic_safety_platform.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;

@Service
public class ReportService {

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private ComplaintRepository complaintRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private UserRepository userRepository;

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Transactional
    public void saveReport(
            String title,
            String description,
            String complaintType,
            String otherDetails,
            String address,
            MultipartFile photo,
            MultipartFile video,
            Double latitude,
            Double longitude,
            String username
    ) throws IOException {

        // Ensure upload folder exists
        File folder = new File(uploadDir);
        if (!folder.exists()) folder.mkdirs();

        // ---------------------------
        // 1) SAVE REPORT (FULL DETAIL)
        // ---------------------------
        Report r = new Report();
        r.setTitle(title);
        r.setDescription(description);
        r.setComplaintType(complaintType);
        r.setOtherDetails(otherDetails);
        r.setAddress(address);
        r.setLatitude(latitude);
        r.setLongitude(longitude);
        r.setStatus("PENDING");
        r.setCreatedDate(LocalDateTime.now());
        r.setSocietyName(username);
        r.setOfficerAssigned("vk7889032@gmail.com"); // default officer

        // Save FILES
        if (photo != null && !photo.isEmpty()) {
            String photoName = System.currentTimeMillis() + "_photo_" + photo.getOriginalFilename();
            photo.transferTo(new File(uploadDir + "/" + photoName));
            r.setPhotoName(photoName);
        }

        if (video != null && !video.isEmpty()) {
            String videoName = System.currentTimeMillis() + "_video_" + video.getOriginalFilename();
            video.transferTo(new File(uploadDir + "/" + videoName));
            r.setVideoName(videoName);
        }

        // Attach user
        userRepository.findByUsername(username).ifPresent(r::setUser);

        reportRepository.save(r);

        // Send Email
        emailService.sendReportEmail(r);

        // -------------------------------------
        // 2) AUTO CREATE COMPLAINT FOR DASHBOARD
        // -------------------------------------
        Complaint c = new Complaint();

        c.setName(username); // or user full name
        c.setAddress(address);
        c.setComplaintType(complaintType);
        c.setProblem(description);
        c.setLatitude(latitude);
        c.setLongitude(longitude);
        c.setOfficerAssigned("vk7889032@gmail.com");
        c.setStatus("Pending");

        complaintRepository.save(c);
    }
}
