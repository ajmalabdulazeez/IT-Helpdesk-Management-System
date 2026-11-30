package com.example.helpdesk.repository;

import com.example.helpdesk.model.It_Asset;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AssetRepository extends JpaRepository<It_Asset, Long> {
    List<It_Asset> findByAssetNameContainingIgnoreCase(String keyword);
}