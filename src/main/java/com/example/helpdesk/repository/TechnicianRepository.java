package com.example.helpdesk.repository;

import com.example.helpdesk.model.Technician;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TechnicianRepository extends JpaRepository<Technician, Long> {
    List<Technician> findByNameContainingIgnoreCase(String keyword);
}