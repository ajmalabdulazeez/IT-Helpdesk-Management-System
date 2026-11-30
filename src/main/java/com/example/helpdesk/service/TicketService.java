package com.example.helpdesk.service;

import com.example.helpdesk.model.AuthSession;
import com.example.helpdesk.model.Technician;
import com.example.helpdesk.model.Ticket;
import com.example.helpdesk.model.TicketResponse;
import com.example.helpdesk.model.User;
import com.example.helpdesk.repository.TechnicianRepository;
import com.example.helpdesk.repository.TicketRepository;
import com.example.helpdesk.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class TicketService {

    private static final List<String> ALL_STATUSES =
            List.of("OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED");
    private static final List<String> TECHNICIAN_STATUSES =
            List.of("IN_PROGRESS", "RESOLVED");

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TechnicianRepository technicianRepository;

    public Ticket create(Ticket ticket) {
        ticket.setStatus("OPEN");
        return ticketRepository.save(ticket);
    }

    public Ticket createFor(AuthSession session, Ticket ticket) {
        if ("EMPLOYEE".equals(session.getRole())) {
            ticket.setUserId(session.getEmployeeId());
        }
        return create(ticket);
    }

    public List<TicketResponse> getAll() {
        return convert(ticketRepository.findAll());
    }

    public List<TicketResponse> getRecent() {
        return convert(ticketRepository.findTop5ByOrderByTicketIdDesc());
    }

    public List<TicketResponse> getForSession(AuthSession session) {
        if ("EMPLOYEE".equals(session.getRole())) {
            if (session.getEmployeeId() == null) return new ArrayList<>();
            return convert(ticketRepository.findByUserId(session.getEmployeeId()));
        }
        if ("TECHNICIAN".equals(session.getRole())) {
            if (session.getTechnicianId() == null) return new ArrayList<>();
            return convert(ticketRepository.findByTechnicianId(session.getTechnicianId()));
        }
        return convert(ticketRepository.findAll());
    }

    // Admin: assign (or unassign) a technician
    public Ticket assign(Long ticketId, Long technicianId) {
        Ticket t = ticketRepository.findById(ticketId).orElse(null);
        if (t == null) return null;

        if (technicianId != null && !technicianRepository.existsById(technicianId)) {
            return null;
        }

        t.setTechnicianId(technicianId);
        if (technicianId != null && "OPEN".equals(t.getStatus())) {
            t.setStatus("IN_PROGRESS");
        }
        return ticketRepository.save(t);
    }

    // Admin: any status. Technician: only on their own tickets, IN_PROGRESS or RESOLVED.
    public Ticket updateStatus(AuthSession session, Long ticketId, String status) {
        boolean isAdmin = "ADMIN".equals(session.getRole());
        boolean isTechnician = "TECHNICIAN".equals(session.getRole());
        if (!isAdmin && !isTechnician) return null;

        Ticket t = ticketRepository.findById(ticketId).orElse(null);
        if (t == null) return null;

        if (isTechnician && !Objects.equals(t.getTechnicianId(), session.getTechnicianId())) {
            return null;
        }

        String value = status == null ? "" : status.toUpperCase();
        List<String> allowed = isAdmin ? ALL_STATUSES : TECHNICIAN_STATUSES;
        if (!allowed.contains(value)) {
            throw new IllegalArgumentException("Invalid status");
        }

        t.setStatus(value);
        return ticketRepository.save(t);
    }

    private List<TicketResponse> convert(List<Ticket> tickets) {
        List<TicketResponse> result = new ArrayList<>();

        for (Ticket t : tickets) {
            String employeeName = "Unknown";
            if (t.getUserId() != null) {
                User user = userRepository.findById(t.getUserId()).orElse(null);
                if (user != null) employeeName = user.getFullName();
            }

            String technicianName = "Not Assigned";
            if (t.getTechnicianId() != null) {
                Technician tech = technicianRepository.findById(t.getTechnicianId()).orElse(null);
                if (tech != null) technicianName = tech.getName();
            }

            result.add(new TicketResponse(t.getTicketId(), t.getTitle(), t.getDescription(),
                    t.getStatus(), employeeName, technicianName, t.getTechnicianId()));
        }
        return result;
    }
}