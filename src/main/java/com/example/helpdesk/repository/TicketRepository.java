package com.example.helpdesk.repository;

import com.example.helpdesk.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findTop5ByOrderByTicketIdDesc();
    long countByStatus(String status);
    List<Ticket> findByUserId(Long userId);
    List<Ticket> findByTechnicianId(Long technicianId);
}