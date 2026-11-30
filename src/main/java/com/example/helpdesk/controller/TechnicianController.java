package com.example.helpdesk.controller;

import com.example.helpdesk.model.Technician;
import com.example.helpdesk.service.TechnicianService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/technicians")
@CrossOrigin(origins = "*")
public class TechnicianController {

    @Autowired
    private TechnicianService technicianService;

    @GetMapping
    public List<Technician> getAll(@RequestParam(required = false) String keyword) {
        return technicianService.getAll(keyword);
    }

    @PostMapping
    public Technician add(@RequestBody Technician t) {
        return technicianService.add(t);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Technician> update(@PathVariable Long id, @RequestBody Technician t) {
        Technician updated = technicianService.update(id, t);
        if (updated == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        technicianService.delete(id);
        return "Technician deleted successfully";
    }
}