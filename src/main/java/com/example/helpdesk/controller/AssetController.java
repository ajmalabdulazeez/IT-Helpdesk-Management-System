package com.example.helpdesk.controller;

import com.example.helpdesk.model.It_Asset;
import com.example.helpdesk.service.AssetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/assets")
@CrossOrigin(origins = "*")
public class AssetController {

    @Autowired
    private AssetService assetService;

    @GetMapping
    public List<It_Asset> getAll(@RequestParam(required = false) String keyword) {
        return assetService.getAll(keyword);
    }

    @PostMapping
    public It_Asset add(@RequestBody It_Asset asset) {
        return assetService.add(asset);
    }

    @PutMapping("/{id}")
    public ResponseEntity<It_Asset> update(@PathVariable Long id, @RequestBody It_Asset asset) {
        It_Asset updated = assetService.update(id, asset);
        if (updated == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        assetService.delete(id);
        return "Asset deleted successfully";
    }
}