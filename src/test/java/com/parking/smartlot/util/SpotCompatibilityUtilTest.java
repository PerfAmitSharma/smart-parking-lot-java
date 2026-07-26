package com.parking.smartlot.util;

import com.parking.smartlot.entity.Vehicle;
import com.parking.smartlot.entity.ParkingSpot;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Spot Compatibility Utility Tests")
class SpotCompatibilityUtilTest {

    @Test
    @DisplayName("Should return compatible spot types for motorcycle")
    void testMotorcycleCompatibility() {
        List<ParkingSpot.SpotType> compatible = SpotCompatibilityUtil.getCompatibleSpotTypes(Vehicle.VehicleType.MOTORCYCLE);
        
        assertNotNull(compatible);
        assertEquals(3, compatible.size());
        assertTrue(compatible.contains(ParkingSpot.SpotType.COMPACT));
        assertTrue(compatible.contains(ParkingSpot.SpotType.STANDARD));
        assertTrue(compatible.contains(ParkingSpot.SpotType.LARGE));
    }

    @Test
    @DisplayName("Should return compatible spot types for car")
    void testCarCompatibility() {
        List<ParkingSpot.SpotType> compatible = SpotCompatibilityUtil.getCompatibleSpotTypes(Vehicle.VehicleType.CAR);
        
        assertNotNull(compatible);
        assertEquals(2, compatible.size());
        assertTrue(compatible.contains(ParkingSpot.SpotType.STANDARD));
        assertTrue(compatible.contains(ParkingSpot.SpotType.LARGE));
        assertFalse(compatible.contains(ParkingSpot.SpotType.COMPACT));
    }

    @Test
    @DisplayName("Should return compatible spot types for bus")
    void testBusCompatibility() {
        List<ParkingSpot.SpotType> compatible = SpotCompatibilityUtil.getCompatibleSpotTypes(Vehicle.VehicleType.BUS);
        
        assertNotNull(compatible);
        assertEquals(1, compatible.size());
        assertTrue(compatible.contains(ParkingSpot.SpotType.LARGE));
    }

    @Test
    @DisplayName("Should check motorcycle compatibility")
    void testMotorcycleIsCompatible() {
        assertTrue(SpotCompatibilityUtil.isCompatible(Vehicle.VehicleType.MOTORCYCLE, ParkingSpot.SpotType.COMPACT));
        assertTrue(SpotCompatibilityUtil.isCompatible(Vehicle.VehicleType.MOTORCYCLE, ParkingSpot.SpotType.STANDARD));
        assertTrue(SpotCompatibilityUtil.isCompatible(Vehicle.VehicleType.MOTORCYCLE, ParkingSpot.SpotType.LARGE));
    }

    @Test
    @DisplayName("Should check car compatibility")
    void testCarIsCompatible() {
        assertFalse(SpotCompatibilityUtil.isCompatible(Vehicle.VehicleType.CAR, ParkingSpot.SpotType.COMPACT));
        assertTrue(SpotCompatibilityUtil.isCompatible(Vehicle.VehicleType.CAR, ParkingSpot.SpotType.STANDARD));
        assertTrue(SpotCompatibilityUtil.isCompatible(Vehicle.VehicleType.CAR, ParkingSpot.SpotType.LARGE));
    }

    @Test
    @DisplayName("Should check bus compatibility")
    void testBusIsCompatible() {
        assertFalse(SpotCompatibilityUtil.isCompatible(Vehicle.VehicleType.BUS, ParkingSpot.SpotType.COMPACT));
        assertFalse(SpotCompatibilityUtil.isCompatible(Vehicle.VehicleType.BUS, ParkingSpot.SpotType.STANDARD));
        assertTrue(SpotCompatibilityUtil.isCompatible(Vehicle.VehicleType.BUS, ParkingSpot.SpotType.LARGE));
    }
}
