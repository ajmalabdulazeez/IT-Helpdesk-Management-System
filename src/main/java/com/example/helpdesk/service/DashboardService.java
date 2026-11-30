package com.example.helpdesk.service;

import com.example.helpdesk.model.DashboardCounts;
import com.example.helpdesk.model.TicketResponse;
import com.example.helpdesk.repository.AssetRepository;
import com.example.helpdesk.repository.TechnicianRepository;
import com.example.helpdesk.repository.TicketRepository;
import com.example.helpdesk.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

    @Service
    public class DashboardService {

        @Autowired
        private TicketRepository ticketRepository;

        @Autowired
        private UserRepository userRepository;

        @Autowired
        private AssetRepository assetRepository;

        @Autowired
        private TechnicianRepository technicianRepository;

        @Autowired
        private TicketService ticketService;

        public DashboardCounts getCounts() {
            return new DashboardCounts(
                    ticketRepository.count(),
                    ticketRepository.countByStatus("OPEN"),
                    userRepository.count(),
                    assetRepository.count(),
                    technicianRepository.count()
            );
        }

        public List<TicketResponse> getRecentTickets() {
            return ticketService.getRecent();
        }
    }

