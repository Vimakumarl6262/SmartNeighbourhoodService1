package com.neighborhood.dynamic_safety_platform.controller;

import com.neighborhood.dynamic_safety_platform.Model.Complaint;
import com.neighborhood.dynamic_safety_platform.repository.ComplaintRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class DashboardController {

    @Autowired
    private ComplaintRepository repo;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<Complaint> complaints = repo.findAll()
                .stream()
                .sorted(Comparator.comparing(Complaint::getId).reversed())
                .collect(Collectors.toList());

        model.addAttribute("complaints", complaints);

        // Stats Calculation
        model.addAttribute("totalReports", complaints.size());
        model.addAttribute("pendingReports", complaints.stream().filter(c -> "Pending".equalsIgnoreCase(c.getStatus())).count());
        model.addAttribute("inProgressReports", complaints.stream().filter(c -> "In Progress".equalsIgnoreCase(c.getStatus())).count());
        model.addAttribute("resolvedReports", complaints.stream().filter(c -> "Resolved".equalsIgnoreCase(c.getStatus())).count());

        return "dashboard";
    }

    // Chart.js ke liye data endpoint
    @GetMapping("/api/analysis/stats")
    @ResponseBody
    public Map<String, Long> getAnalysisStats() {
        List<Complaint> all = repo.findAll();
        Map<String, Long> stats = new HashMap<>();
        stats.put("pending", all.stream().filter(c -> "Pending".equalsIgnoreCase(c.getStatus())).count());
        stats.put("resolved", all.stream().filter(c -> "Resolved".equalsIgnoreCase(c.getStatus())).count());
        stats.put("progress", all.stream().filter(c -> "In Progress".equalsIgnoreCase(c.getStatus())).count());
        return stats;
    }

    @GetMapping("/dashboard/latest")
    @ResponseBody
    public List<Complaint> latestMapData() {
        return repo.findAll().stream()
                .filter(c -> c.getLatitude() != null && c.getLongitude() != null)
                .sorted(Comparator.comparing(Complaint::getId).reversed())
                .collect(Collectors.toList());
    }

    @GetMapping("/report_form")
    public String openReportForm() {
        return "report_form";
    }
}