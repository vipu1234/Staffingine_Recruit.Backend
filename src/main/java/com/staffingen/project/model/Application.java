package com.staffingen.project.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "applications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    @Column(name = "desired_role")
    private String desiredRole;

    @Column(columnDefinition = "LONGTEXT")
    private String resumeText;

    @Column(name = "extracted_skills")
    private String extractedSkills;

    @Column(name = "match_percent")
    private Integer matchPercent;

    @Column(nullable = false)
    private String status = "Pending";

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}
