package com.parking.smartlot.repository;

import com.parking.smartlot.entity.ParkingTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface ParkingTransactionRepository extends JpaRepository<ParkingTransaction, String> {

    List<ParkingTransaction> findByVehicleLicensePlate(String licensePlate);

    List<ParkingTransaction> findByStatus(ParkingTransaction.TransactionStatus status);

    Optional<ParkingTransaction> findByVehicleIdAndStatusNot(String vehicleId, ParkingTransaction.TransactionStatus status);

    int countByStatus(ParkingTransaction.TransactionStatus status);

    @Query("SELECT SUM(pt.feeCharged) FROM ParkingTransaction pt WHERE pt.status = :status")
    Optional<BigDecimal> sumFeeByStatus(@Param("status") ParkingTransaction.TransactionStatus status);

    @Query("SELECT AVG(pt.feeCharged) FROM ParkingTransaction pt WHERE pt.status = :status")
    Optional<BigDecimal> averageFeeByStatus(@Param("status") ParkingTransaction.TransactionStatus status);

    @Query("SELECT AVG(pt.durationMinutes) FROM ParkingTransaction pt WHERE pt.status = :status")
    Optional<Double> averageDurationByStatus(@Param("status") ParkingTransaction.TransactionStatus status);

    @Query("SELECT COUNT(DISTINCT pt.vehicle.licensePlate) FROM ParkingTransaction pt")
    long countDistinctVehicles();

    @Query("SELECT pt.vehicleType, COUNT(pt) as transactions, SUM(pt.feeCharged) as revenue, AVG(pt.feeCharged) as avg_fee, AVG(pt.durationMinutes) as avg_duration " +
           "FROM ParkingTransaction pt WHERE pt.status = :status GROUP BY pt.vehicleType")
    List<Object[]> getRevenueByVehicleType(@Param("status") ParkingTransaction.TransactionStatus status);
}
