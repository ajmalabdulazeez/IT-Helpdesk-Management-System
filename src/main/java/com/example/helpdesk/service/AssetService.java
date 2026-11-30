package com.example.helpdesk.service;

import com.example.helpdesk.model.It_Asset;
import com.example.helpdesk.repository.AssetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AssetService {

    @Autowired
    private AssetRepository assetRepository;

    public List<It_Asset> getAll(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return assetRepository.findAll();
        }
        return assetRepository.findByAssetNameContainingIgnoreCase(keyword);
    }

    public It_Asset add(It_Asset asset) {
        return assetRepository.save(asset);
    }

    public It_Asset update(Long id, It_Asset newData) {
        It_Asset a = assetRepository.findById(id).orElse(null);
        if (a == null) return null;

        a.setAssetName(newData.getAssetName());
        a.setAssetType(newData.getAssetType());
        a.setStatus(newData.getStatus());
        a.setUserId(newData.getUserId());
        return assetRepository.save(a);
    }

    public void delete(Long id) {
        assetRepository.deleteById(id);
    }
}