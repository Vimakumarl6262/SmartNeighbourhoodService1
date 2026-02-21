package com.neighborhood.dynamic_safety_platform.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class OfficerAssignmentService {

    private final Map<String, List<String>> officerMap = Map.of(
            "Electricity Board", List.of("vivek@gmail.com", "rohit@gmail.com"),
            "Police Station", List.of("raj@gmail.com", "amit@gmail.com"),
            "Protest", List.of("raj@gmail.com", "amit@gmail.com"),
            "Road/Construction", List.of("rohan@gmail.com", "deepak@gmail.com")
    );

    public String assignOfficer(String complaintType) {
        List<String> officers = officerMap.get(complaintType);
        return officers != null ? officers.get(0) : "admin@gmail.com";
    }
}
