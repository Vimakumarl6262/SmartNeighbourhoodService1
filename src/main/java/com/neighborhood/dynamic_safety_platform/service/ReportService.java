package com.neighborhood.dynamic_safety_platform.service;

import com.neighborhood.dynamic_safety_platform.Model.Report;
import com.neighborhood.dynamic_safety_platform.Model.User;
import com.neighborhood.dynamic_safety_platform.repository.ReportRepository;
import com.neighborhood.dynamic_safety_platform.repository.UserRepository;
import com.neighborhood.dynamic_safety_platform.dto.SocietyStats;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReportService {

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private SmsService smsService;

    @Autowired
    private UserRepository userRepository;

    @Value("${file.upload-dir}")
    private String uploadDir;

    // map complaint type to officer numbers
    private String getOfficerNumberForType(String type){
        if(type == null) return "9876543210";
        String t = type.toLowerCase();
        if(t.contains("police")) return "9123456780";
        if(t.contains("electricity")) return "9001122334";
        if(t.contains("road")) return "9009988776";
        return "9876543210";
    }

    public void saveReport(String title,
                           String description,
                           String complaintType,
                           String otherDetails,
                           String address,
                           MultipartFile photo,
                           MultipartFile video,
                           Double latitude,
                           Double longitude,
                           String username) throws IOException {

        Report r = new Report();
        r.setTitle(title);
        r.setDescription(description);
        r.setComplaintType(complaintType);
        r.setOtherDetails(otherDetails);
        r.setAddress(address);
        r.setLatitude(latitude);
        r.setLongitude(longitude);
        r.setCreatedDate(LocalDateTime.now());
        r.setStatus("PENDING");

        // set societyName from username or leave null
        r.setSocietyName(username);

        // save photo
        if(photo != null && !photo.isEmpty()){
            String photoName = System.currentTimeMillis() + "_photo_" + photo.getOriginalFilename();
            File dest = new File(uploadDir, photoName);
            dest.getParentFile().mkdirs();
            photo.transferTo(dest);
            r.setPhotoName(photoName);
        }

        // save video
        if(video != null && !video.isEmpty()){
            String videoName = System.currentTimeMillis() + "_video_" + video.getOriginalFilename();
            File dest2 = new File(uploadDir, videoName);
            dest2.getParentFile().mkdirs();
            video.transferTo(dest2);
            r.setVideoName(videoName);
        }

        // priority logic
        if(complaintType != null && complaintType.toLowerCase().contains("police")) r.setPriority("HIGH");
        else if(complaintType != null && complaintType.toLowerCase().contains("electricity")) r.setPriority("MEDIUM");
        else r.setPriority("LOW");

        // try attach user entity (optional)
        userRepository.findByUsername(username).ifPresent(r::setUser);

        // save report
        Report saved = reportRepository.save(r);

        // send SMS to department number
        String deptNumber = getOfficerNumberForType(complaintType);
        String msg = "New Report: " + (title == null ? "Untitled" : title) + 
                     " | Type: " + (complaintType==null?"General":complaintType) +
                     " | Address: " + (address==null?"N/A":address);
        smsService.sendSms(deptNumber, msg);

        // optionally send to additional numbers...
    }

    public List<Report> getAllReports(){
        return reportRepository.findAllByOrderByCreatedDateDesc();
    }

    public List<SocietyStats> getTopSocieties(){
        return reportRepository.findTopSocieties();
    }
}
