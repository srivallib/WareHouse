package com.example.warehouse.warehouses.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;

@Entity
@Table(name = "warehouses")
public class Warehouse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(nullable = false, unique = true)
    private String businessUnitCode;

    @Column(nullable = false)
    private String locationCode;

    @Column(nullable = false)
    private int capacity;

    @Column(nullable = false)
    private int stock;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant archivedAt;

    protected Warehouse() {
    }

    public Warehouse(String businessUnitCode, String locationCode, int capacity, int stock, Instant createdAt) {
        this.businessUnitCode = businessUnitCode;
        this.locationCode = locationCode;
        this.capacity = capacity;
        this.stock = stock;
        this.createdAt = createdAt;
    }

    public boolean isArchived() {
        return archivedAt != null;
    }

    public void archive(Instant archivedAt) {
        this.archivedAt = archivedAt;
    }

    public void replace(String locationCode, int capacity, int stock) {
        this.locationCode = locationCode;
        this.capacity = capacity;
        this.stock = stock;
    }

    public Long getId() {
        return id;
    }

    public Long getVersion() {
        return version;
    }

    public String getBusinessUnitCode() {
        return businessUnitCode;
    }

    public String getLocationCode() {
        return locationCode;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getStock() {
        return stock;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getArchivedAt() {
        return archivedAt;
    }
}
