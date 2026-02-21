package com.neighborhood.dynamic_safety_platform.repository;

import com.neighborhood.dynamic_safety_platform.Model.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {
    
    // Custom query to find all reports submitted by a specific user.
    // Spring Data JPA will automatically generate the SQL query for this method.
    List<Report> findByUserId(Long userId);
}