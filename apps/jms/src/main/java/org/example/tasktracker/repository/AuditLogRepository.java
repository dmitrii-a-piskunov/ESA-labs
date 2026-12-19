package org.example.tasktracker.repository;

import java.util.List;

import org.example.tasktracker.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Integer> {
    List<AuditLog> findAllByOrderByChangedAtDescIdDesc();
}
