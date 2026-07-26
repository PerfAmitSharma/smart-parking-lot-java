package com.parking.smartlot.service;

import com.parking.smartlot.entity.ParkingTransaction;
import com.parking.smartlot.entity.Vehicle;
import com.parking.smartlot.exception.VehicleNotFoundException;
import com.parking.smartlot.repository.ParkingTransactionRepository;
import com.parking.smartlot.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final ParkingTransactionRepository transactionRepository;

    public Vehicle getVehicleByLicensePlate(String licensePlate) {
        return vehicleRepository.findByLicensePlate(licensePlate)
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found: " + licensePlate));
    }

    public List<ParkingTransaction> getTransactionHistory(String licensePlate) {
        log.info("Fetching transaction history for vehicle: {}", licensePlate);
        return transactionRepository.findByVehicleLicensePlate(licensePlate);
    }

    public List<Vehicle> getCurrentlyParkedVehicles() {
        log.info("Fetching currently parked vehicles");
        return vehicleRepository.findByStatus(Vehicle.VehicleStatus.ENTERED);
    }

    public Map<String, Object> getStatistics() {
        log.info("Generating parking lot statistics");

        long totalTransactions = transactionRepository.count();
        long completedTransactions = transactionRepository
                .findByStatus(ParkingTransaction.TransactionStatus.COMPLETED).size();
        BigDecimal totalRevenue = transactionRepository
                .sumFeeByStatus(ParkingTransaction.TransactionStatus.COMPLETED)
                .orElse(BigDecimal.ZERO);
        BigDecimal averageFee = transactionRepository
                .averageFeeByStatus(ParkingTransaction.TransactionStatus.COMPLETED)
                .orElse(BigDecimal.ZERO);
        long vehicleCount = transactionRepository.countDistinctVehicles();
        Double averageDuration = transactionRepository
                .averageDurationByStatus(ParkingTransaction.TransactionStatus.COMPLETED)
                .orElse(0.0);

        Map<String, Object> statistics = new LinkedHashMap<>();
        statistics.put("totalTransactions", totalTransactions);
        statistics.put("completedTransactions", completedTransactions);
        statistics.put("totalRevenue", totalRevenue);
        statistics.put("averageFee", averageFee);
        statistics.put("vehicleCount", vehicleCount);
        statistics.put("averageDuration", Math.round(averageDuration));
        statistics.put("revenueByVehicleType", getRevenueByVehicleType());

        return statistics;
    }

    private List<Map<String, Object>> getRevenueByVehicleType() {
        List<Object[]> results = transactionRepository
                .getRevenueByVehicleType(ParkingTransaction.TransactionStatus.COMPLETED);

        return results.stream()
                .map(row -> {
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put("vehicleType", row[0]);
                    map.put("transactions", row[1]);
                    map.put("revenue", row[2]);
                    map.put("avg_fee", row[3]);
                    map.put("avg_duration", row[4]);
                    return map;
                })
                .collect(Collectors.toList());
    }
}
