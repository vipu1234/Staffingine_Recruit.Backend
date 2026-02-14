package com.staffingen.project.repository;

import com.staffingen.project.model.JobOpening;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobOpeningRepository extends JpaRepository<JobOpening, Long> {
    List<JobOpening> findByActiveTrueOrderByCreatedAtDesc();
    long countByActiveTrue();
}
