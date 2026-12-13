package org.practice.lld.parkinglot;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public class HourlyPricing implements PricingStrategy{
    private Map<VehicleType, Integer> rateMap = new HashMap<>();
    public HourlyPricing(Map<VehicleType, Integer> rateMap) {
        this.rateMap = Map.copyOf(rateMap);
    }

    @Override
    public double calculateFee(Ticket ticket, Instant exitTime) {
        VehicleType type = ticket.vehicle().getVehicleType();
        Integer rate = rateMap.get(type);
        if(rate == null) {
            throw new IllegalArgumentException("No rate for " + type);
        }
        if(exitTime.isBefore(ticket.entryTime())) {
            throw new IllegalArgumentException("exit time can't be earlier than entry time");
        }
        long seconds = Duration.between(ticket.entryTime(), exitTime).toSeconds();
        long hours = Math.max(1L, (seconds + 3599)/3600);
        return rate*hours;
    }
}
