package com.example.helpdesk.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "technicians")
public class Technician {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "technician_id")
    private Long technicianId;

    private String name;
    private String email;
    private String specialization;

    @Column(name = "availability_status")
    private String availabilityStatus;

}