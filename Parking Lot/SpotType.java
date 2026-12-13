package org.practice.lld.parkinglot;

import java.util.Set;

public enum SpotType {
    SMALL(Set.of(VehicleType.BIKE)),
    MEDIUM(Set.of(VehicleType.BIKE, VehicleType.CAR)),
    LARGE(Set.of(VehicleType.BIKE, VehicleType.CAR, VehicleType.TRUCK));

    private final Set<VehicleType> allowed;
    SpotType(Set<VehicleType> allowed) {
        this.allowed = allowed;
    }

    boolean accepts(VehicleType type) {
        return allowed.contains(type);
    }
}
