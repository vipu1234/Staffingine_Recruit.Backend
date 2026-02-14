package com.staffingen.project.controller;

import com.staffingen.project.model.Candidate;
import com.staffingen.project.model.DashboardStats;
import com.staffingen.project.model.Application;
import com.staffingen.project.model.SystemLog;
import com.staffingen.project.repository.ApplicationRepository;
import com.staffingen.project.repository.SystemLogRepository;
import com.staffingen.project.service.RecruitmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private RecruitmentService recruitmentService;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private SystemLogRepository systemLogRepository;

    @GetMapping("/stats")
    public ResponseEntity<DashboardStats> getStats() {
        return ResponseEntity.ok(recruitmentService.getGlobalStats());
    }

    @GetMapping("/candidates")
    public ResponseEntity<List<Candidate>> getCandidates() {
        return ResponseEntity.ok(recruitmentService.getTopMatches());
    }

    @GetMapping("/chart-data")
    public ResponseEntity<List<Map<String, Object>>> getChartData() {
        return ResponseEntity.ok(recruitmentService.getMonthlySourcingData());
    }

    @GetMapping("/logs")
    public ResponseEntity<List<SystemLog>> getSystemLogs() {
        return ResponseEntity.ok(systemLogRepository.findTop20ByOrderByTimestampDesc());
    }

    /**
     * Skill Heatmap: aggregate all extracted skills and return frequency counts
     */
    @GetMapping("/analytics/skills")
    public ResponseEntity<List<Map<String, Object>>> getSkillAnalytics() {
        List<Application> allApps = applicationRepository.findAll();
        Map<String, Integer> skillCount = new HashMap<>();

        for (Application app : allApps) {
            if (app.getExtractedSkills() != null && !app.getExtractedSkills().equals("N/A")) {
                String[] skills = app.getExtractedSkills().split(",");
                for (String skill : skills) {
                    String trimmed = skill.trim().toLowerCase();
                    if (!trimmed.isEmpty()) {
                        skillCount.merge(trimmed, 1, Integer::sum);
                    }
                }
            }
        }

        int total = allApps.size() > 0 ? allApps.size() : 1;
        List<Map<String, Object>> result = skillCount.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(10)
            .map(e -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("skill", e.getKey());
                m.put("count", e.getValue());
                m.put("percent", Math.round((e.getValue() * 100.0) / total));
                return m;
            })
            .collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    /**
     * Hiring Funnel: count how many applications are in each status stage
     */
    @GetMapping("/analytics/funnel")
    public ResponseEntity<List<Map<String, Object>>> getHiringFunnel() {
        List<Application> allApps = applicationRepository.findAll();
        int total = allApps.size();

        String[] stages = {"Pending", "Screening", "Interviewing", "Hired", "Rejected"};
        Map<String, Long> counts = allApps.stream()
            .collect(Collectors.groupingBy(Application::getStatus, Collectors.counting()));

        long applied = total;
        long screening = counts.getOrDefault("Screening", 0L) + counts.getOrDefault("Interviewing", 0L) + counts.getOrDefault("Hired", 0L);
        long interviewing = counts.getOrDefault("Interviewing", 0L) + counts.getOrDefault("Hired", 0L);
        long hired = counts.getOrDefault("Hired", 0L);
        long rejected = counts.getOrDefault("Rejected", 0L);

        List<Map<String, Object>> funnel = new ArrayList<>();
        funnel.add(Map.of("stage", "Applied", "count", applied, "percent", 100));
        funnel.add(Map.of("stage", "Screening", "count", screening, "percent", total > 0 ? Math.round(screening * 100.0 / total) : 0));
        funnel.add(Map.of("stage", "Interviewing", "count", interviewing, "percent", total > 0 ? Math.round(interviewing * 100.0 / total) : 0));
        funnel.add(Map.of("stage", "Hired", "count", hired, "percent", total > 0 ? Math.round(hired * 100.0 / total) : 0));
        funnel.add(Map.of("stage", "Rejected", "count", rejected, "percent", total > 0 ? Math.round(rejected * 100.0 / total) : 0));

        return ResponseEntity.ok(funnel);
    }
}