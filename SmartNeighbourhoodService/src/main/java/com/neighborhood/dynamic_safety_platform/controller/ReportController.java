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
                               @RequestParam String description,
                               @RequestParam(required = false) MultipartFile photo,
                               Principal principal, Model model) {
        if (principal == null) {
            return "redirect:/login"; // Redirect to login if user is not authenticated
        }

        try {
            reportService.saveReport(title, description, photo, principal.getName());
            model.addAttribute("success", "Report submitted successfully! Thank you for your contribution.");
            // Redirect to dashboard after successful submission
            return "redirect:/dashboard?username=" + principal.getName();
        } catch (IOException e) {
            model.addAttribute("error", "Error uploading photo. Please try again.");
            return "report_form";
        }
    }
}