package org.practice.lld.parkinglot;

import java.time.Instant;
import java.util.Objects;

public record Ticket(String ticketId, Vehicle vehicle, ParkingSpot spot, Instant entryTime) {
    public Ticket {
        Objects.requireNonNull(ticketId);
        Objects.requireNonNull(vehicle);
        Objects.requireNonNull(spot);
        Objects.requireNonNull(entryTime);
    }
}
