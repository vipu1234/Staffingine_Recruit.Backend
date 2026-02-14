package com.staffingen.project.controller;

import com.staffingen.project.model.Application;
import com.staffingen.project.model.User;
import com.staffingen.project.repository.ApplicationRepository;
import com.staffingen.project.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/candidate")
@CrossOrigin(origins = "*")
public class CandidateController {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Get applications for a specific candidate by email
     */
    @GetMapping("/applications")
    public ResponseEntity<List<Application>> getMyApplications(@RequestParam String email) {
        List<Application> apps = applicationRepository.findByEmail(email);
        return ResponseEntity.ok(apps);
    }

    /**
     * Update candidate profile (phone number)
     */
    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String phone = body.get("phone");

        return userRepository.findByEmail(email)
            .map(user -> {
                if (phone != null) user.setPhone(phone);
                userRepository.save(user);
                return ResponseEntity.ok(Map.of(
                    "message", "Profile updated successfully",
                    "phone", user.getPhone() != null ? user.getPhone() : ""
                ));
            })
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get candidate profile info
     */
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@RequestParam String email) {
        return userRepository.findByEmail(email)
            .map(user -> ResponseEntity.ok(Map.of(
                "email", user.getEmail(),
                "role", user.getRole(),
                "phone", user.getPhone() != null ? user.getPhone() : ""
            )))
            .orElse(ResponseEntity.notFound().build());
    }
}
