package com.example.helpdesk.model;

public class AuthSession {

    private final String username;
    private final String role;
    private final Long employeeId;
    private final Long technicianId;

    public AuthSession(String username, String role, Long employeeId, Long technicianId) {
        this.username = username;
        this.role = role;
        this.employeeId = employeeId;
        this.technicianId = technicianId;
    }

    public String getUsername() { return username; }
    public String getRole() { return role; }
    public Long getEmployeeId() { return employeeId; }
    public Long getTechnicianId() { return technicianId; }
}