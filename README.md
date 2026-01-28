# OPD Token Allocation Engine

## System Design

The OPD Token Allocation Engine is designed to handle hospital outpatient department bookings with elastic capacity management and priority-based scheduling. It uses a multi-layered architecture:

- **Controller Layer**: Exposes REST APIs for doctor, slot, and token management.
- **Service Layer**: Contains the core business logic for token allocation, prioritization, and slot management.
- **Repository Layer**: Handles data persistence using Spring Data JPA with an H2 in-memory database.
- **Model Layer**: Defines entities like Doctor, Slot, and Token, along with enums for Priority and Source.

## Token Allocation Algorithm

The system implements a **Priority-Based Elastic Allocation Algorithm**:

1.  **Priority Hierarchy**: `EMERGENCY (5) > PAID_PRIORITY (4) > FOLLOW_UP (3) > WALK_IN (2) > ONLINE (1)`.
2.  **Allocation Flow**:
    - When a request comes, the system searches for the first available slot for the doctor.
    - If a slot has capacity, the token is assigned.
    - If all slots are full, the system attempts to **bump** the lowest priority patient from the earliest slot whose priority is lower than the new patient.
    - The bumped patient is then recursively (or iteratively) moved to the next available slot or cancelled if no space exists.
3.  **Emergency Handling**: Emergency tokens override slot capacity. They are inserted into the current/nearest slot regardless of the hard limit.
4.  **Cancellations/No-shows**: These free up slot capacity, which can then be used by new or reallocated patients.
5.  **Doctor Delays**: Handled by shifting all subsequent slot `startTime` and `endTime` by the delay duration.

## Edge Cases Handled

-   **Slot Saturation**: If no slots can accommodate even with prioritization, the system throws a runtime exception.
-   **Priority Bumping Failures**: If a bumped patient cannot find any subsequent slot, their token is marked as CANCELLED (notifying them to reschedule).
-   **Emergency Overload**: Emergencies always succeed but increase `currentOccupancy` beyond `maxCapacity`, which is reflected in reports.
-   **Delay Management**: Shifts are applied to all future slots for that doctor to maintain sequence.

## How to Run

### Prerequisites
- Java 17
- Maven 3.6+

### Steps
1.  Navigate to the project root: `cd OPDDoctor`
2.  Build the project: `mvn clean install`
3.  Run the application: `mvn spring-boot:run`

### Simulation
Upon startup, the `OpdSimulation` class automatically runs a scenario involving:
- 3 Doctors with multiple slots.
- Capacity filling and priority-based bumping.
- Emergency insertion.
- Cancellation and No-show marking.
- Doctor delay handling.

Check the console output for the step-by-step trace of the simulation.

### Sample API Requests

#### Create Doctor
```bash
curl -X POST http://localhost:8080/api/doctors \
-H "Content-Type: application/json" \
-d '{"name": "Dr. House", "specialization": "Diagnostic Medicine"}'
```

#### Create Slot
```bash
curl -X POST http://localhost:8080/api/slots \
-H "Content-Type: application/json" \
-d '{"doctorId": 1, "startTime": "09:00:00", "endTime": "10:00:00", "maxCapacity": 10}'
```

#### Generate Token
```bash
curl -X POST http://localhost:8080/api/tokens \
-H "Content-Type: application/json" \
-d '{"patientName": "John Doe", "doctorId": 1, "priority": "PAID_PRIORITY", "source": "PAID_PRIORITY"}'
```

#### Insert Emergency
```bash
curl -X POST http://localhost:8080/api/tokens/emergency \
-H "Content-Type: application/json" \
-d '{"patientName": "Critical Patient", "doctorId": 1}'
```
