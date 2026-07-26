package com.parking.smartlot.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "parking_transactions", indexes = {
    @Index(name = "idx_transaction_status", columnList = "status"),
    @Index(name = "idx_transaction_vehicle", columnList = "vehicle_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingTransaction {
    @Id
    @Column(name = "id", length = 36)
    private String id;

    @ManyToOne
    @JoinColumn(name = "vehicle_id", nullable = false, foreignKey = @ForeignKey(name = "fk_transaction_vehicle"))
    private Vehicle vehicle;

    @ManyToOne
    @JoinColumn(name = "spot_id", nullable = false, foreignKey = @ForeignKey(name = "fk_transaction_spot"))
    private ParkingSpot spot;

    @Column(name = "entry_time", nullable = false)
    private LocalDateTime entryTime;

    @Column(name = "exit_time")
    private LocalDateTime exitTime;

    @Column(name = "duration_minutes")
    private Long durationMinutes;

    @Column(name = "vehicle_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private Vehicle.VehicleType vehicleType;

    @Column(name = "fee_charged", precision = 10, scale = 2)
    private BigDecimal feeCharged;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private TransactionStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public enum TransactionStatus {
        PARKED,
        COMPLETED,
        CANCELLED
    }
}
