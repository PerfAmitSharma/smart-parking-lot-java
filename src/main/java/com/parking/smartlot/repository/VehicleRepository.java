package com.parking.smartlot.repository;

import com.parking.smartlot.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, String> {

    Optional<Vehicle> findByLicensePlate(String licensePlate);

    List<Vehicle> findByStatus(Vehicle.VehicleStatus status);

    List<Vehicle> findByVehicleType(Vehicle.VehicleType vehicleType);

    int countByStatusAndVehicleType(Vehicle.VehicleStatus status, Vehicle.VehicleType vehicleType);

    int countByStatus(Vehicle.VehicleStatus status);
}
