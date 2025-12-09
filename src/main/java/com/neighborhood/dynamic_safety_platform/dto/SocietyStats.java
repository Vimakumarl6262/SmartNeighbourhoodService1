package com.neighborhood.dynamic_safety_platform.dto;

public class SocietyStats {

    private String societyName;
    private Long totalReports;

    public SocietyStats() {
        // default constructor for serialization
    }

    public SocietyStats(String societyName, Long totalReports) {
        this.societyName = societyName;
        this.totalReports = totalReports;
    }

    public String getSocietyName() {
        return societyName;
    }

    public void setSocietyName(String societyName) {
        this.societyName = societyName;
    }

    public Long getTotalReports() {
        return totalReports;
    }

    public void setTotalReports(Long totalReports) {
        this.totalReports = totalReports;
    }
}
