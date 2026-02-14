package com.staffingen.project.repository;

import com.staffingen.project.model.SystemLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SystemLogRepository extends JpaRepository<SystemLog, Long> {
    List<SystemLog> findTop20ByOrderByTimestampDesc();
}
