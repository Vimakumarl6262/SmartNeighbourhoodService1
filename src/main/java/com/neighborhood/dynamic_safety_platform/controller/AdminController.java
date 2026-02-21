package com.neighborhood.dynamic_safety_platform.controller;

import com.neighborhood.dynamic_safety_platform.Model.Complaint;
import com.neighborhood.dynamic_safety_platform.Model.Report;
import com.neighborhood.dynamic_safety_platform.repository.ComplaintRepository;
import com.neighborhood.dynamic_safety_platform.repository.ReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private ComplaintRepository complaintRepo;

    @Autowired
    private ReportRepository reportRepo;

    @GetMapping("/panel")
    public String adminPanel(Model model) {
        // Fetching all reports sorted by ID descending
        List<Report> reports = reportRepo.findAll()
                .stream()
                .sorted((a, b) -> b.getId().compareTo(a.getId()))
                .collect(Collectors.toList());
        
        model.addAttribute("complaints", reports);
        return "admin_panel"; 
    }

    @PostMapping("/update-status")
    @ResponseBody
    public ResponseEntity<String> updateStatus(@RequestParam Long id, @RequestParam String status) {
        Optional<Report> reportOpt = reportRepo.findById(id);
        if (reportOpt.isPresent()) {
            Report report = reportOpt.get();
            report.setStatus(status);
            reportRepo.save(report);

            // Sync with Complaint Table for Dashboard consistency
            List<Complaint> syncList = complaintRepo.findAll();
            for(Complaint c : syncList) {
                // Matching via description/problem to update dashboard status
                if(c.getProblem() != null && c.getProblem().equals(report.getDescription())) {
                    c.setStatus(status);
                    complaintRepo.save(c);
                }
            }
            return ResponseEntity.ok("Status synced successfully");
        }
        return ResponseEntity.status(404).body("Report not found");
    }

    @DeleteMapping("/delete/{id}")
    @ResponseBody
    public ResponseEntity<String> deleteComplaint(@PathVariable Long id) {
        if (reportRepo.existsById(id)) {
            reportRepo.deleteById(id);
            return ResponseEntity.ok("Deleted");
        }
        return ResponseEntity.status(404).body("Not found");
    }
}