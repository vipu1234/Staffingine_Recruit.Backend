package com.staffingen.project.controller;

import com.staffingen.project.model.Interview;
import com.staffingen.project.repository.InterviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/interviews")
@CrossOrigin(origins = "*")
public class InterviewController {

    @Autowired
    private InterviewRepository interviewRepository;

    /**
     * Schedule a new interview
     */
    @PostMapping("/schedule")
    public ResponseEntity<?> scheduleInterview(@RequestBody Interview interview) {
        Interview saved = interviewRepository.save(interview);
        return ResponseEntity.ok(Map.of(
            "message", "Interview scheduled successfully!",
            "interview", saved
        ));
    }

    /**
     * Get all scheduled interviews
     */
    @GetMapping("")
    public ResponseEntity<List<Interview>> getAllInterviews() {
        return ResponseEntity.ok(interviewRepository.findAllByOrderByInterviewDateAscInterviewTimeAsc());
    }

    /**
     * Delete an interview
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteInterview(@PathVariable Long id) {
        interviewRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Interview cancelled"));
    }
}
