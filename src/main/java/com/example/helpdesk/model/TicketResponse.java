package com.example.helpdesk.model;

public class TicketResponse {

    private Long ticketId;
    private String title;
    private String description;
    private String status;
    private String employeeName;
    private String technicianName;
    private Long technicianId;

    public TicketResponse(Long ticketId, String title, String description, String status,
                          String employeeName, String technicianName, Long technicianId) {
        this.ticketId = ticketId;
        this.title = title;
        this.description = description;
        this.status = status;
        this.employeeName = employeeName;
        this.technicianName = technicianName;
        this.technicianId = technicianId;
    }

    public Long getTicketId() { return ticketId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public String getEmployeeName() { return employeeName; }
    public String getTechnicianName() { return technicianName; }
    public Long getTechnicianId() { return technicianId; }
}