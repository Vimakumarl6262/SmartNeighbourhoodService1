package com.neighborhood.dynamic_safety_platform.service;

import com.neighborhood.dynamic_safety_platform.Model.Complaint;
import com.neighborhood.dynamic_safety_platform.repository.ComplaintRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class ComplaintService {

    @Autowired
    private ComplaintRepository repo;

    @Autowired
    private EmailService emailService;

    private static final String UPLOAD_DIR = "uploads/";

    public void saveComplaint(
            String name,
            String address,
            String problem,
            String complaintType,
            String officerEmail,
            String lat,
            String lng,
            MultipartFile image,
            MultipartFile video
    ) throws Exception {

        Complaint c = new Complaint();
        c.setName(name);
        c.setAddress(address);
        c.setProblem(problem);
        c.setComplaintType(complaintType);
        c.setOfficerAssigned(officerEmail);
        c.setLatitude(Double.parseDouble(lat));
        c.setLongitude(Double.parseDouble(lng));

        Files.createDirectories(Path.of(UPLOAD_DIR));

        // 📸 IMAGE SAVE
        if (image != null && !image.isEmpty()) {
            String imgPath = UPLOAD_DIR + System.currentTimeMillis()
                    + "_" + image.getOriginalFilename();
            image.transferTo(new File(imgPath));
            c.setImagePath(imgPath);
        }

        // 🎥 VIDEO SAVE
        if (video != null && !video.isEmpty()) {
            String vidPath = UPLOAD_DIR + System.currentTimeMillis()
                    + "_" + video.getOriginalFilename();
            video.transferTo(new File(vidPath));
            c.setVideoPath(vidPath);
        }

        repo.save(c);

        // 📧 SEND EMAIL WITH ATTACHMENTS
        emailService.sendComplaintEmail(c);
    }
}
