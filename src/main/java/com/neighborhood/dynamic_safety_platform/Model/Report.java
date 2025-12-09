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

    @Column(columnDefinition = "TEXT")
    private String description;

    private String complaintType;
    @Column(columnDefinition = "TEXT")
    private String otherDetails;

    // Who submitted (society/area or username)
    private String societyName;

    // Path/filename for photo and video
    private String photoName;
    private String videoName;

    // Location details
    private String address;
    private Double latitude;
    private Double longitude;

    // AI analysis fields (keep existing)
    private String aiCategory;
    private int urgencyScore; // e.g., 1-10

    // Status & priority
    private String status; // PENDING / IN_REVIEW / REACHED / RESOLVED
    private String priority; // HIGH / MEDIUM / LOW

    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;

    // Many-to-one relationship with User
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}
