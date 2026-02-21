package com.neighborhood.dynamic_safety_platform.Model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Complaint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String address;
    private String problem;
    private String complaintType;

    private Double latitude;
    private Double longitude;

    private String officerAssigned;

    private String imagePath;   
    private String videoPath;   

    private String status = "Pending";
}
