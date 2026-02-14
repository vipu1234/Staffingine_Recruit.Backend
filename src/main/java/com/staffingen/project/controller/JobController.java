package com.staffingen.project.controller;

import com.staffingen.project.model.JobOpening;
import com.staffingen.project.repository.JobOpeningRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
@CrossOrigin(origins = "*")
public class JobController {

    @Autowired
    private JobOpeningRepository jobOpeningRepository;

    /**
     * Get all active job openings (public — for job seekers to browse)
     */
    @GetMapping("/openings")
    public ResponseEntity<List<JobOpening>> getActiveOpenings() {
        return ResponseEntity.ok(jobOpeningRepository.findByActiveTrueOrderByCreatedAtDesc());
    }

    /**
     * Create a job opening (admin)
     */
    @PostMapping("/openings")
    public ResponseEntity<?> createOpening(@RequestBody JobOpening job) {
        job.setActive(true);
        JobOpening saved = jobOpeningRepository.save(job);
        return ResponseEntity.ok(saved);
    }

    /**
     * Delete / deactivate a job opening (admin)
     */
    @DeleteMapping("/openings/{id}")
    public ResponseEntity<?> deleteOpening(@PathVariable Long id) {
        return jobOpeningRepository.findById(id)
            .map(job -> {
                job.setActive(false);
                jobOpeningRepository.save(job);
                return ResponseEntity.ok(Map.of("message", "Job opening deactivated"));
            })
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Update a job opening (admin)
     */
    @PutMapping("/openings/{id}")
    public ResponseEntity<?> updateOpening(@PathVariable Long id, @RequestBody JobOpening updated) {
        return jobOpeningRepository.findById(id)
            .map(job -> {
                if (updated.getTitle() != null) job.setTitle(updated.getTitle());
                if (updated.getDescription() != null) job.setDescription(updated.getDescription());
                if (updated.getSalaryRange() != null) job.setSalaryRange(updated.getSalaryRange());
                if (updated.getLocation() != null) job.setLocation(updated.getLocation());
                if (updated.getSkills() != null) job.setSkills(updated.getSkills());
                job.setActive(updated.isActive());
                jobOpeningRepository.save(job);
                return ResponseEntity.ok(job);
            })
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get ALL job openings including inactive (for admin management)
     */
    @GetMapping("/openings/all")
    public ResponseEntity<List<JobOpening>> getAllOpenings() {
        return ResponseEntity.ok(jobOpeningRepository.findAll());
    }
}
