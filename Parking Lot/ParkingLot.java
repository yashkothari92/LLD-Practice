package org.practice.lld.parkinglot;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ParkingLot {
    private final List<ParkingFloor> floors;
    private final PricingStrategy pricingStrategy;
    private final Map<String, Ticket> activeTickets;

    public ParkingLot(List<ParkingFloor> floors, PricingStrategy pricingStrategy) {
        this.floors = List.copyOf(floors);
        this.pricingStrategy = pricingStrategy;
        this.activeTickets = new ConcurrentHashMap<>();
    }

    public Ticket park(Vehicle vehicle) {
        for(ParkingFloor floor : floors) {
            Optional<ParkingSpot> spot = floor.tryParkVehicle(vehicle);
            if(spot.isPresent()) {
                Ticket ticket = new Ticket(UUID.randomUUID().toString(), vehicle, spot.get(), Instant.now());
                activeTickets.put(ticket.ticketId(), ticket);
                return ticket;
            }
        }
        throw new IllegalStateException("Parking lot full for "+ vehicle.getVehicleType());
    }

    public double unpark(String ticketId, PaymentStrategy payment) {
        Ticket ticket = activeTickets.remove(ticketId);
        if (ticket == null) throw new IllegalArgumentException("Invalid ticket "+ticketId);
        double amount = 0.0;
        try {
            amount = pricingStrategy.calculateFee(ticket, Instant.now());
            payment.pay(amount);
        }
        catch(RuntimeException e) {
            activeTickets.put(ticketId, ticket);
            throw e;
        }
        ticket.spot().unPark();
        return amount;
    }
}
