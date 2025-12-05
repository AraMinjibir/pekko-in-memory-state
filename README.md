# pekko-in-memory-state
A minimal demo showing an Apache Pekko Typed actor that manages a single booking's in-memory state. Files are split with separation of concerns (state / commands / actor).

## What it models

- `BookingState` holds:
    - `bookingReference: String` (empty by default)
    - `paymentStatus: Boolean` (false by default)
    - `technicianStatus: String` (empty by default)

- Commands:
    - `CreateBooking(ref, replyTo)`
    - `MakePayment(replyTo)`
    - `AssignTechnician(name, replyTo)`
    - `GetState(replyTo)`

- Business rules (enforced inside the actor):
    - Cannot create a booking if one already exists.
    - Cannot pay if booking does not exist or payment already done.
    - Cannot assign technician unless booking exists **and** payment has been made.

## Run locally

1. Build and run:
   ```bash
   sbt run