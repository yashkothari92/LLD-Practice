package org.practice.lld.parkinglot;

public class VehicleFactory {
    VehicleType vehicleType;

    static Vehicle createVehicle(String licensePlate, VehicleType vehicleType) {
        return switch(vehicleType) {
            case BIKE -> new Bike(licensePlate);
            case CAR -> new Car(licensePlate);
            case TRUCK -> new Truck(licensePlate);
        };
    }
}
