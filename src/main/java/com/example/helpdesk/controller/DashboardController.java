package com.example.helpdesk.controller;



import com.example.helpdesk.model.DashboardCounts;
import com.example.helpdesk.model.TicketResponse;
import com.example.helpdesk.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

    @RestController
    @RequestMapping("/dashboard")
    @CrossOrigin(origins = "*")
    public class DashboardController {

        @Autowired
        private DashboardService dashboardService;

        @GetMapping("/counts")
        public DashboardCounts counts() {
            return dashboardService.getCounts();
        }

        @GetMapping("/recent-tickets")
        public List<TicketResponse> recentTickets() {
            return dashboardService.getRecentTickets();
        }
    }

