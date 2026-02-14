package com.staffingen.project.repository;

import com.staffingen.project.model.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Map;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByStatus(String status);
    List<Application> findByEmail(String email);
    List<Application> findAllByOrderByCreatedAtDesc();

    long countByStatus(String status);

    List<Application> findTop5ByOrderByCreatedAtDesc();

    @Query(value = "SELECT DATE_FORMAT(created_at, '%b') as month, " +
            "YEAR(created_at) as year, COUNT(*) as count " +
            "FROM applications " +
            "WHERE created_at >= DATE_SUB(NOW(), INTERVAL 6 MONTH) " +
            "GROUP BY YEAR(created_at), MONTH(created_at), DATE_FORMAT(created_at, '%b') " +
            "ORDER BY YEAR(created_at), MONTH(created_at)", nativeQuery = true)
    List<Map<String, Object>> findMonthlyCounts();
}
