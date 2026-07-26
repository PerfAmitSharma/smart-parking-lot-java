package com.parking.smartlot.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "vehicles", indexes = {
    @Index(name = "idx_license_plate", columnList = "license_plate", unique = true),
    @Index(name = "idx_vehicle_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicle {
    @Id
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "license_plate", unique = true, nullable = false)
    private String licensePlate;

    @Column(name = "vehicle_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private VehicleType vehicleType;

    @Column(name = "entry_time")
    private LocalDateTime entryTime;

    @ManyToOne
    @JoinColumn(name = "current_spot_id", foreignKey = @ForeignKey(name = "fk_vehicle_spot"))
    private ParkingSpot currentSpot;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private VehicleStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public enum VehicleType {
        MOTORCYCLE,
        CAR,
        BUS
    }

    public enum VehicleStatus {
        ENTERED,
        EXITED
    }
}
