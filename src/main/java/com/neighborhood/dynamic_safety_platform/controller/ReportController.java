package com.neighborhood.dynamic_safety_platform.controller;

import com.neighborhood.dynamic_safety_platform.Model.Report;
import com.neighborhood.dynamic_safety_platform.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.security.Principal;

@Controller
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping("/report-issue")
    public String showReportForm(Model model) {
        model.addAttribute("report", new Report());
        return "report_form"; // Renders report_form.html
    }
    
    @PostMapping("/submit-report")
    public String submitReport(@RequestParam String title,
                               @RequestParam(required = false) String description,
                               @RequestParam(required = false) String complaintType,
                               @RequestParam(required = false) String otherDetails,
                               @RequestParam(required = false) String address,
                               @RequestParam(required = false) MultipartFile photo,
                               @RequestParam(required = false) MultipartFile video,
                               @RequestParam(required = false) Double latitude,
                               @RequestParam(required = false) Double longitude,
                               Principal principal, Model model) {
        if (principal == null) {
            return "redirect:/login"; // Redirect to login if user is not authenticated
        }

        try {
            reportService.saveReport(title, description, complaintType, otherDetails, address, photo, video, latitude, longitude, principal.getName());
            model.addAttribute("success", "Report submitted successfully! Thank you for your contribution.");
            // Redirect to dashboard after successful submission
            return "redirect:/dashboard";
        } catch (IOException e) {
            model.addAttribute("error", "Error uploading file. Please check file size and try again.");
            e.printStackTrace();
            return "report_form";
        }
    }
}