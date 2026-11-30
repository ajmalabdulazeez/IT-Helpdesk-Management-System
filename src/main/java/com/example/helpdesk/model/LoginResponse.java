package com.example.helpdesk.model;

public class LoginResponse {

    private final String token;
    private final String username;
    private final String role;
    private final Long employeeId;
    private final Long technicianId;

    public LoginResponse(String token, String username, String role,
                         Long employeeId, Long technicianId) {
        this.token = token;
        this.username = username;
        this.role = role;
        this.employeeId = employeeId;
        this.technicianId = technicianId;
    }

    public String getToken() { return token; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public Long getEmployeeId() { return employeeId; }
    public Long getTechnicianId() { return technicianId; }
}