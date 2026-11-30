package com.example.helpdesk.model;

public class DashboardCounts {

    private long totalTickets;
    private long openTickets;
    private long totalUsers;
    private long totalAssets;
    private long totalTechnicians;

    public DashboardCounts(long totalTickets, long openTickets, long totalUsers,
                           long totalAssets, long totalTechnicians) {
        this.totalTickets = totalTickets;
        this.openTickets = openTickets;
        this.totalUsers = totalUsers;
        this.totalAssets = totalAssets;
        this.totalTechnicians = totalTechnicians;
    }

    public long getTotalTickets() { return totalTickets; }
    public long getOpenTickets() { return openTickets; }
    public long getTotalUsers() { return totalUsers; }
    public long getTotalAssets() { return totalAssets; }
    public long getTotalTechnicians() { return totalTechnicians; }
}