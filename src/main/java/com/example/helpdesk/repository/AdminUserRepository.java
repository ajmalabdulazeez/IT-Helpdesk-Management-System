package com.example.helpdesk.repository;

import com.example.helpdesk.model.AdminUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AdminUserRepository extends JpaRepository<AdminUser, Long> {
    Optional<AdminUser> findByUsername(String username);

    void deleteByEmployeeId(Long employeeId);
    void deleteByTechnicianId(Long technicianId);
}