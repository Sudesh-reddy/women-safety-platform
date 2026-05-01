package com.safesphere.repository;

import com.safesphere.model.IncidentReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IncidentReportRepository extends JpaRepository<IncidentReport, Long> {
    List<IncidentReport> findTop10ByOrderByCreatedAtDesc();
}
