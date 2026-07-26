package com.parking.smartlot.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "parking_spots", indexes = {
    @Index(name = "idx_spot_available", columnList = "is_available"),
    @Index(name = "idx_spot_type", columnList = "spot_type")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingSpot {
    @Id
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "spot_number", unique = true, nullable = false)
    private Integer spotNumber;

    @Column(name = "floor", nullable = false)
    private Integer floor;

    @Column(name = "spot_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private SpotType spotType;

    @Column(name = "is_available", nullable = false)
    private Boolean isAvailable = true;

    @Column(name = "current_vehicle_id")
    private String currentVehicleId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public enum SpotType {
        COMPACT,    // Only motorcycles
        STANDARD,   // Motorcycles and cars
        LARGE       // All vehicle types
    }
}
