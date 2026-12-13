# Parking Lot (LLD)

Package: `org.practice.lld.parkinglot` | Java 21 | Focus: clean ownership of state, Strategy pattern, thread safety

## 1. Problem

Multi-floor parking lot. Vehicles (bike, car, truck) park in a suitable free spot, get a ticket on entry, and pay a fee based on duration on exit.

**Requirements**
- Multiple floors, each with spots of SMALL / MEDIUM / LARGE
- Bike fits any spot, car fits MEDIUM and LARGE, truck fits LARGE only
- Park gives a ticket; unpark takes payment, frees the spot
- Fee is per hour by vehicle type, partial hours round up, minimum 1 hour
- Payment method is chosen by the customer at exit (card, cash)
- Safe under concurrent entry and exit

## 2. Class map

```
ParkingLot ──1..n──> ParkingFloor ──1..n──> ParkingSpot ──0..1──> Vehicle
    │
    ├── Map<ticketId, Ticket>     (Ticket holds the ParkingSpot and the Vehicle)
    └── PricingStrategy           (HourlyPricing)

unpark(ticketId, PaymentStrategy)  (CardPayment, CashPayment)
```

| Class | Owns / does |
|---|---|
| `ParkingSpot` | Its own occupancy. `tryPark` (atomic claim), `unPark`. Knows its `SpotType`. |
| `SpotType` (enum) | Which `VehicleType`s it accepts (`accepts`). Declaration order SMALL, MEDIUM, LARGE is used for sorting. |
| `ParkingFloor` | Immutable list of spots, sorted smallest first. `tryParkVehicle` returns the claimed spot. |
| `Ticket` (record) | `ticketId, vehicle, spot, entryTime`. Immutable. Exit time is not stored. |
| `PricingStrategy` / `HourlyPricing` | `calculateFee(ticket, exitTime)`. Rates injected as a map. |
| `PaymentStrategy` | `pay(amount)`. Chosen per call. |
| `ParkingLot` | Coordinator only: find, create ticket, look up, price, pay, free. |

## 3. Core flow

**park(vehicle)**
1. For each floor: `floor.tryParkVehicle(vehicle)`
2. First success: create Ticket (UUID, spot, `Instant.now()`), store in map, return it
3. No floor succeeded: throw `IllegalStateException` (lot full)

**unpark(ticketId, payment)**
1. `activeTickets.remove(ticketId)` is the atomic claim. `null` means invalid or already used.
2. Inside `try`: `calculateFee`, then `payment.pay`
3. On failure: put the ticket back, rethrow
4. On success: `ticket.spot().unPark()`, return the fee

## 4. Design decisions (the "why")

- **Who owns state:** spot owns occupancy, ticket owns "which spot and when", lot only coordinates.
- **Fit rule lives in the enum.** `SpotType.MEDIUM(Set.of(BIKE, CAR))`. Adding VAN means editing one enum, with no `if` chains.
- **Smallest fitting spot first:** a bike should not take a LARGE spot. Floor sorts once in the constructor (spots never change), and the sort is stable.
- **Pricing is lot configuration** (constructor injection). **Payment is the customer's choice** (method parameter).
- **Rates are data, not code:** `Map<VehicleType, Integer>`, copied with `Map.copyOf`.
- **Immutability:** `Ticket` is a record, floors use `List.copyOf` / `.toList()`, so no outside code can change internals.
- **Optional over null:** `tryParkVehicle` returns `Optional<ParkingSpot>`.

## 5. Concurrency (the likely follow-up)

- **Check-then-act race:** `find free spot` then `park` lets two threads pick the same spot, and the loser is rejected even though other spots are free.
  Fix: `tryPark` is `synchronized`, re-checks and claims in one step, and returns `boolean`.
  ```java
  synchronized boolean tryPark(Vehicle v) {
      if (!canFit(v)) return false;   // taken meanwhile, or does not fit
      this.vehicle = v;
      return true;
  }
  ```
- **Double exit:** `ConcurrentHashMap.remove(ticketId)` returns the value only once, so only one thread gets the ticket.
- **Lock granularity:** one lock per spot, so cars parking in different spots never block each other.
- **`volatile Vehicle`** so unsynchronized reads (`isFree`) are not stale.
- **Lock-free alternative:** `AtomicReference<Vehicle>` with `compareAndSet(null, v)`.

## 6. Failure handling

- Payment or pricing fails: ticket is restored, exception rethrown, the spot was never freed.
- Spot is freed only after payment succeeds.
- Invalid or reused ticket: `IllegalArgumentException`.
- Lot full: `IllegalStateException`.
- Exit before entry or unknown vehicle type in pricing: `IllegalArgumentException`.

## 7. Pricing formula

```java
long seconds = Duration.between(entry, exit).toSeconds();
long hours = Math.max(1L, (seconds + 3599) / 3600);   // integer division rounds up
return rate * hours;
```
Sanity check: 5400 s gives 2 hours, 3600 s gives 1 hour, 10 s gives 1 hour (minimum).
Careful: `/ 3600.0` breaks the rounding trick.

## 8. Extensions (answers ready)

| Follow-up | Answer |
|---|---|
| New vehicle or spot type (VAN, EV) | Add enum value and its allowed set. Lot and floor unchanged. |
| Weekend or flat pricing | New `PricingStrategy`. |
| Nearest spot with multiple gates (not implemented) | `park(vehicle, gate)`. Spot stores `Map<gateId, distance>`. Extract `SpotAllocationStrategy`, ordering is `comparing(spotType).thenComparingInt(distanceFrom(gate))`. Pre-sort per gate, or a PriorityQueue per gate and spot type at scale. `tryPark` stays the atomic claim. |
| Testability | Inject a `Clock` instead of `Instant.now()`. |
| Real money | `BigDecimal` or `long` paise, not `double`. |
| Persistence and scale | Ticket map moves to DB or Redis, spot claim becomes an atomic DB update. |

## 9. Mistakes I made (do not repeat)

- Check-then-act on spots instead of an atomic claim
- Operator precedence in `ceil(seconds + 3599/3600.0)`
- Floating-point division where integer division was needed
- Missing return paths, `null` returns, no constructor injection
- Injecting a mutable map into the lot, or `Map.copyOf` on a map that must be mutated
- Swallowing exceptions in `unpark` and returning as if payment succeeded
- Habit to build: plug in one number after any formula, and ask "who owns this state?" before each line

## 10. Two-minute interview script

"ParkingLot coordinates floors, a pricing strategy, and a map of active tickets. A floor holds spots sorted smallest first. Each spot owns its occupancy and exposes an atomic `tryPark`. Park walks the floors and returns a Ticket that holds the spot and entry time. Unpark claims the ticket with `ConcurrentHashMap.remove`, prices it through the strategy, takes payment through the strategy the customer chose, and frees the spot only after payment succeeds. Pricing is configuration, payment is a per-call choice, and fit rules live in the enum, so new vehicle types and pricing models do not touch the lot."

## 11. TODO

- [ ] Concurrency test: many threads parking in a small lot, assert no double booking
- [ ] Unit tests for `HourlyPricing` (rounding, exit before entry, missing rate)
- [ ] Gate-aware `SpotAllocationStrategy`
