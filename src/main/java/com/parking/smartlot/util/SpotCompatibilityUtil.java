package com.parking.smartlot.util;

import com.parking.smartlot.entity.Vehicle;
import com.parking.smartlot.entity.ParkingSpot;
import java.util.ArrayList;
import java.util.List;

public class SpotCompatibilityUtil {

    private static final java.util.Map<Vehicle.VehicleType, List<ParkingSpot.SpotType>> COMPATIBILITY_MAP = 
        new java.util.HashMap<>();

    static {
        COMPATIBILITY_MAP.put(Vehicle.VehicleType.MOTORCYCLE, 
            List.of(ParkingSpot.SpotType.COMPACT, ParkingSpot.SpotType.STANDARD, ParkingSpot.SpotType.LARGE));
        COMPATIBILITY_MAP.put(Vehicle.VehicleType.CAR, 
            List.of(ParkingSpot.SpotType.STANDARD, ParkingSpot.SpotType.LARGE));
        COMPATIBILITY_MAP.put(Vehicle.VehicleType.BUS, 
            List.of(ParkingSpot.SpotType.LARGE));
    }

    public static List<ParkingSpot.SpotType> getCompatibleSpotTypes(Vehicle.VehicleType vehicleType) {
        return COMPATIBILITY_MAP.getOrDefault(vehicleType, new ArrayList<>());
    }

    public static boolean isCompatible(Vehicle.VehicleType vehicleType, ParkingSpot.SpotType spotType) {
        return getCompatibleSpotTypes(vehicleType).contains(spotType);
    }
}
