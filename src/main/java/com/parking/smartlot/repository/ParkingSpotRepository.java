package com.parking.smartlot.repository;

import com.parking.smartlot.entity.ParkingSpot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParkingSpotRepository extends JpaRepository<ParkingSpot, String> {

    @Query("SELECT ps FROM ParkingSpot ps WHERE ps.isAvailable = true AND ps.spotType IN :spotTypes ORDER BY ps.floor ASC, ps.spotType DESC, ps.spotNumber ASC LIMIT 1")
    Optional<ParkingSpot> findFirstAvailableSpot(@Param("spotTypes") List<ParkingSpot.SpotType> spotTypes);

    List<ParkingSpot> findByFloor(Integer floor);

    List<ParkingSpot> findBySpotType(ParkingSpot.SpotType spotType);

    List<ParkingSpot> findByIsAvailableTrue();

    List<ParkingSpot> findByIsAvailableFalse();

    int countByIsAvailableTrue();

    int countByIsAvailableFalse();

    int countBySpotTypeAndIsAvailableTrue(ParkingSpot.SpotType spotType);

    int countBySpotTypeAndIsAvailableFalse(ParkingSpot.SpotType spotType);

    int countBySpotType(ParkingSpot.SpotType spotType);
}
