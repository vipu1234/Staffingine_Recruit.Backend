package com.staffingen.project.repository;

import com.staffingen.project.model.Interview;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InterviewRepository extends JpaRepository<Interview, Long> {
    List<Interview> findByApplicationId(Long applicationId);
    List<Interview> findAllByOrderByInterviewDateAscInterviewTimeAsc();
}
