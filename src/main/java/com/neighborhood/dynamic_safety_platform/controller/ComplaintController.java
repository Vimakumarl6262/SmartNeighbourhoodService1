package com.neighborhood.dynamic_safety_platform.controller;

import com.neighborhood.dynamic_safety_platform.service.ComplaintService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
public class ComplaintController {

    @Autowired
    private ComplaintService service;

    private static final Map<String, String> OFFICER_MAP = new HashMap<>();
    static {
        OFFICER_MAP.put("Electricity Board", "vk7889032@gmail.com");
        OFFICER_MAP.put("Police Station", "vk7889032@gmail.com");
        OFFICER_MAP.put("Protest", "vk7889032@gmail.com");
        OFFICER_MAP.put("Road/Construction", "vk7889032@gmail.com");
        OFFICER_MAP.put("Other", "vk7889032@gmail.com");
    }

    @PostMapping("/submit-complaint")
    public String submit(
            @RequestParam String name,
            @RequestParam String address,
            @RequestParam String problem,
            @RequestParam String complaintType,
            @RequestParam String lat,
            @RequestParam String lng,
            @RequestParam("image") MultipartFile image,
            @RequestParam(value = "video", required = false) MultipartFile video
    ) throws Exception {

        String officerEmail = OFFICER_MAP.getOrDefault(
                complaintType, "vk7889032@gmail.com");

        service.saveComplaint(
                name, address, problem, complaintType,
                officerEmail, lat, lng, image, video
        );

        return "OK";
    }
}
