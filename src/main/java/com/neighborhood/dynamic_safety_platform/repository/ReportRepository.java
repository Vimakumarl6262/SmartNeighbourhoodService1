package com.neighborhood.dynamic_safety_platform.repository;

import com.neighborhood.dynamic_safety_platform.Model.Report;
import com.neighborhood.dynamic_safety_platform.dto.SocietyStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {

    List<Report> findByUserId(Long userId);

    List<Report> findAllByOrderByCreatedDateDesc();

    @Query("SELECT new com.neighborhood.dynamic_safety_platform.dto.SocietyStats(r.societyName, COUNT(r)) " +
           "FROM Report r GROUP BY r.societyName ORDER BY COUNT(r) DESC")
    List<SocietyStats> findTopSocieties();
}
