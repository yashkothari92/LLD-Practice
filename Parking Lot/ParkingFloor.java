package org.practice.lld.parkinglot;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class ParkingFloor {
    private final int floorNumber;
    private final List<ParkingSpot> spotList;

    public ParkingFloor(int floorNumber, List<ParkingSpot> spotList) {
        this.floorNumber = floorNumber;
        this.spotList = List.copyOf(spotList);
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public Optional<ParkingSpot> tryParkVehicle(Vehicle vehicle) {
        return spotList.stream()
                .sorted(Comparator.comparing(ParkingSpot::getSpotType))
                .filter(spot -> spot.tryPark(vehicle))
                .findFirst();


    }
}
