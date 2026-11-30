package com.example.helpdesk.service;

import com.example.helpdesk.model.Technician;
import com.example.helpdesk.repository.TechnicianRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TechnicianService {

    private static final String DEFAULT_PASSWORD = "welcome123";

    @Autowired
    private TechnicianRepository technicianRepository;

    @Autowired
    private AuthService authService;

    public List<Technician> getAll(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return technicianRepository.findAll();
        }
        return technicianRepository.findByNameContainingIgnoreCase(keyword);
    }

    public Technician add(Technician t) {
        Technician saved = technicianRepository.save(t);
        authService.createAccount(saved.getEmail(), DEFAULT_PASSWORD,
                "TECHNICIAN", null, saved.getTechnicianId());
        return saved;
    }

    public Technician update(Long id, Technician newData) {
        Technician t = technicianRepository.findById(id).orElse(null);
        if (t == null) return null;

        t.setName(newData.getName());
        t.setEmail(newData.getEmail());
        t.setSpecialization(newData.getSpecialization());
        t.setAvailabilityStatus(newData.getAvailabilityStatus());
        return technicianRepository.save(t);
    }

    @Transactional
    public void delete(Long id) {
        authService.deleteTechnicianAccount(id);
        technicianRepository.deleteById(id);
    }
}