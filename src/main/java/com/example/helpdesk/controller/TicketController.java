package com.example.helpdesk.controller;

import com.example.helpdesk.model.AuthSession;
import com.example.helpdesk.model.Ticket;
import com.example.helpdesk.model.TicketResponse;
import com.example.helpdesk.service.TicketService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
@CrossOrigin(origins = "*")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    @GetMapping
    public List<TicketResponse> getAllTickets(HttpServletRequest request) {
        AuthSession session = (AuthSession) request.getAttribute("session");
        return ticketService.getForSession(session);
    }

    @PostMapping
    public Ticket createTicket(@RequestBody Ticket ticket, HttpServletRequest request) {
        AuthSession session = (AuthSession) request.getAttribute("session");
        return ticketService.createFor(session, ticket);
    }

    @PutMapping("/{id}/assign")
    public ResponseEntity<Ticket> assign(@PathVariable Long id,
                                         @RequestBody Map<String, String> body) {
        String value = body.get("technicianId");
        Long technicianId = (value == null || value.isBlank()) ? null : Long.valueOf(value);

        Ticket ticket = ticketService.assign(id, technicianId);
        if (ticket == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(ticket);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Ticket> updateStatus(@PathVariable Long id,
                                               @RequestBody Map<String, String> body,
                                               HttpServletRequest request) {
        AuthSession session = (AuthSession) request.getAttribute("session");
        try {
            Ticket ticket = ticketService.updateStatus(session, id, body.get("status"));
            if (ticket == null) return ResponseEntity.notFound().build();
            return ResponseEntity.ok(ticket);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}