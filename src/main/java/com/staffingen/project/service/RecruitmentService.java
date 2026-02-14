package com.staffingen.project.service;

import com.staffingen.project.model.Application;
import com.staffingen.project.model.Candidate;
import com.staffingen.project.model.DashboardStats;
import com.staffingen.project.repository.ApplicationRepository;
import com.staffingen.project.repository.JobOpeningRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecruitmentService {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private JobOpeningRepository jobOpeningRepository;

    /**
     * Real dashboard stats from database
     */
    public DashboardStats getGlobalStats() {
        long sourced = applicationRepository.count();
        long activeRoles = jobOpeningRepository.countByActiveTrue();
        long hired = applicationRepository.countByStatus("Hired");
        long total = sourced > 0 ? sourced : 1;
        long nonRejected = sourced - applicationRepository.countByStatus("Rejected");
        long automationPercent = sourced > 0 ? Math.round((nonRejected * 100.0) / total) : 0;

        return new DashboardStats(
                String.valueOf(sourced),
                String.valueOf(activeRoles),
                automationPercent + "%",
                String.valueOf(hired)
        );
    }

    /**
     * Top 5 most recent applications with real match scores
     */
    public List<Candidate> getTopMatches() {
        List<Application> recent = applicationRepository.findTop5ByOrderByCreatedAtDesc();
        return recent.stream().map(app -> new Candidate(
                "SE-" + app.getId(),
                app.getName(),
                app.getDesiredRole() != null ? app.getDesiredRole() : "General",
                (app.getMatchPercent() != null ? app.getMatchPercent() : 0) + "%"
        )).collect(Collectors.toList());
    }

    /**
     * Dynamic monthly sourcing data from last 6 months
     */
    public List<Map<String, Object>> getMonthlySourcingData() {
        List<Map<String, Object>> raw = applicationRepository.findMonthlyCounts();
        if (raw == null || raw.isEmpty()) {
            // Fallback if no data
            return Arrays.asList(
                    Map.of("name", "No Data", "applicants", 0)
            );
        }
        return raw.stream().map(row -> {
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("name", row.get("month"));
            point.put("applicants", ((Number) row.get("count")).intValue());
            return point;
        }).collect(Collectors.toList());
    }
}