package org.practice.lld.parkinglot;

public class ParkingSpot {
    private final String id;
    private volatile Vehicle vehicle;
    private final SpotType spotType;

    public ParkingSpot(String id, SpotType spotType) {
        this.id = id;
        this.spotType = spotType;
    }

    public String getId() {
        return id;
    }

    public SpotType getSpotType() {
        return spotType;
    }

    private boolean isFree() {
        return vehicle == null;
    }

    private boolean canFit(Vehicle vehicle) {
        return isFree() && spotType.accepts(vehicle.getVehicleType());
    }

    synchronized boolean tryPark(Vehicle v) {
        if(!canFit(v)) {
            return false;
        }
        this.vehicle = v;
        return true;
    }

    synchronized void unPark() {
        if(!isFree()) {
            this.vehicle = null;
        } else {
            throw new IllegalStateException("Spot "+ id +" is already free");
        }
    }
}
