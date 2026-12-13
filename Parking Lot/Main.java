package org.practice.lld.parkinglot;

import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        ParkingFloor floor = new ParkingFloor(1, List.of(
                new ParkingSpot("S1", SpotType.SMALL),
                new ParkingSpot("M1", SpotType.MEDIUM),
                new ParkingSpot("L1", SpotType.LARGE)));

        PricingStrategy pricing = new HourlyPricing(Map.of(
                VehicleType.BIKE, 10, VehicleType.CAR, 20, VehicleType.TRUCK, 40));
        ParkingLot lot = new ParkingLot(List.of(floor), pricing);

        Ticket bike  = lot.park(new Bike("MH12-B1"));
        Ticket car   = lot.park(new Car("MH12-C1"));
        Ticket truck = lot.park(new Truck("MH12-T1"));
        System.out.println(bike.spot().getId() + " " + car.spot().getId() + " " + truck.spot().getId());

        System.out.println("Car fee: " + lot.unpark(car.ticketId(), new CardPayment()));

        lot.park(new Truck("MH12-T2"));   // expect IllegalStateException: lot full
    }
}
