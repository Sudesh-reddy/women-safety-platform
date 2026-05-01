package com.safesphere.repository;

import com.safesphere.model.SafetyAlert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SafetyAlertRepository extends JpaRepository<SafetyAlert, Long> {
    List<SafetyAlert> findTop10ByOrderByCreatedAtDesc();
}
