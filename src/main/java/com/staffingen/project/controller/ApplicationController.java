package com.staffingen.project.controller;

import com.staffingen.project.model.Application;
import com.staffingen.project.model.SystemLog;
import com.staffingen.project.repository.ApplicationRepository;
import com.staffingen.project.repository.SystemLogRepository;
import com.staffingen.project.service.ResumeParserService;
import com.staffingen.project.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
@CrossOrigin(origins = "*")
public class ApplicationController {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private ResumeParserService resumeParserService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private EmailService emailService;

    @Autowired
    private SystemLogRepository systemLogRepository;

    /**
     * Submit a new application with PDF resume upload
     */
    @PostMapping("/submit")
    public ResponseEntity<?> submitApplication(
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam("desiredRole") String desiredRole,
            @RequestParam(value = "resume", required = false) MultipartFile resume) {

        try {
            Application app = new Application();
            app.setName(name);
            app.setEmail(email);
            app.setDesiredRole(desiredRole);
            app.setStatus("Pending");

            if (resume != null && !resume.isEmpty()) {
                String resumeText = resumeParserService.extractText(resume);
                app.setResumeText(resumeText);
                List<String> skills = resumeParserService.extractSkills(resumeText);
                app.setExtractedSkills(String.join(", ", skills));
                int matchPercent = resumeParserService.calculateMatchPercent(skills, desiredRole);
                app.setMatchPercent(matchPercent);
            } else {
                app.setResumeText("No resume uploaded");
                app.setExtractedSkills("N/A");
                app.setMatchPercent(0);
            }

            Application saved = applicationRepository.save(app);

            messagingTemplate.convertAndSend("/topic/applications", Map.of(
                "type", "NEW_APPLICATION",
                "message", name + " applied for " + desiredRole,
                "candidateName", name,
                "role", desiredRole,
                "matchScore", saved.getMatchPercent() != null ? saved.getMatchPercent() : 0,
                "timestamp", java.time.LocalDateTime.now().toString()
            ));

            // Log the new application
            SystemLog log = new SystemLog();
            log.setAction("NEW_APPLICATION");
            log.setPerformedBy("system");
            log.setDetails(name + " applied for " + desiredRole);
            log.setTimestamp(LocalDateTime.now());
            systemLogRepository.save(log);

            try {
                emailService.sendApplicationReceivedEmail(name, email, desiredRole);
            } catch (Exception emailEx) {
                System.err.println("Email send failed (non-blocking): " + emailEx.getMessage());
            }

            return ResponseEntity.ok(Map.of(
                "message", "Application submitted successfully!",
                "matchPercent", saved.getMatchPercent(),
                "extractedSkills", saved.getExtractedSkills()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to process application: " + e.getMessage()));
        }
    }

    /**
     * Get all applications (admin)
     */
    @GetMapping("")
    public ResponseEntity<List<Application>> getAllApplications() {
        return ResponseEntity.ok(applicationRepository.findAllByOrderByCreatedAtDesc());
    }

    /**
     * Update application status (ATS workflow)
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return applicationRepository.findById(id)
            .map(app -> {
                String newStatus = body.get("status");
                String oldStatus = app.getStatus();
                app.setStatus(newStatus);
                applicationRepository.save(app);

                // Get current user for logging
                String performer = "admin";
                try {
                    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                    if (auth != null && auth.getName() != null) {
                        performer = auth.getName();
                    }
                } catch (Exception ignored) {}

                // Save system log
                SystemLog log = new SystemLog();
                log.setAction("STATUS_CHANGE");
                log.setPerformedBy(performer);
                log.setDetails(app.getName() + ": " + oldStatus + " → " + newStatus);
                log.setTimestamp(LocalDateTime.now());
                systemLogRepository.save(log);

                messagingTemplate.convertAndSend("/topic/applications", Map.of(
                    "type", "STATUS_CHANGE",
                    "message", app.getName() + " status changed to " + newStatus,
                    "candidateName", app.getName(),
                    "role", app.getDesiredRole(),
                    "newStatus", newStatus,
                    "timestamp", java.time.LocalDateTime.now().toString()
                ));

                try {
                    emailService.sendStatusUpdateEmail(app.getName(), app.getEmail(), newStatus, app.getDesiredRole());
                } catch (Exception emailEx) {
                    System.err.println("Email send failed (non-blocking): " + emailEx.getMessage());
                }

                return ResponseEntity.ok(Map.of("message", "Status updated to: " + newStatus));
            })
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Export all applications as CSV
     */
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportCSV() {
        List<Application> apps = applicationRepository.findAllByOrderByCreatedAtDesc();
        StringBuilder csv = new StringBuilder();
        csv.append("ID,Name,Email,Desired Role,Match %,Skills,Status,Applied At\n");
        for (Application app : apps) {
            csv.append(app.getId()).append(",");
            csv.append("\"").append(safe(app.getName())).append("\",");
            csv.append("\"").append(safe(app.getEmail())).append("\",");
            csv.append("\"").append(safe(app.getDesiredRole())).append("\",");
            csv.append(app.getMatchPercent() != null ? app.getMatchPercent() : 0).append(",");
            csv.append("\"").append(safe(app.getExtractedSkills())).append("\",");
            csv.append("\"").append(safe(app.getStatus())).append("\",");
            csv.append("\"").append(app.getCreatedAt() != null ? app.getCreatedAt().toString() : "").append("\"\n");
        }
        byte[] bytes = csv.toString().getBytes();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "applications_export.csv");
        return ResponseEntity.ok().headers(headers).body(bytes);
    }

    private String safe(String val) {
        return val != null ? val.replace("\"", "\"\"") : "";
    }
}

