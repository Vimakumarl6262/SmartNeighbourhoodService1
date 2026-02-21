package com.neighborhood.dynamic_safety_platform.Model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "reports")
@Data
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;
    
    // Path to the stored photo/video file
    private String mediaPath;

    // Location details
    private double latitude;
    private double longitude;
    
    // AI analysis fields
    private String aiCategory;
    private int urgencyScore; // e.g., 1-10
    
    private LocalDateTime createdDate;

    // Many-to-one relationship with the User who created the report
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}