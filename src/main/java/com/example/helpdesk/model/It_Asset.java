package com.example.helpdesk.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "assets")
public class It_Asset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "asset_id")
    private Long assetId;

    @Column(name = "asset_name")
    private String assetName;

    @Column(name = "asset_type")
    private String assetType;

    private String status;

    @Column(name = "user_id")
    private Long userId;
}