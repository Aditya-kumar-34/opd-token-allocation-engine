package com.opd.tokenengine.simulation;

import com.opd.tokenengine.model.*;
import com.opd.tokenengine.service.ScheduleService;
import com.opd.tokenengine.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OpdSimulation implements CommandLineRunner {

    private final ScheduleService scheduleService;
    private final TokenService tokenService;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("--- Starting OPD Token Allocation Simulation ---");

        // 1. Create Doctors
        Doctor d1 = scheduleService.createDoctor(Doctor.builder().name("Dr. Smith").specialization("Cardiology").build());
        Doctor d2 = scheduleService.createDoctor(Doctor.builder().name("Dr. Jones").specialization("Orthopedics").build());
        Doctor d3 = scheduleService.createDoctor(Doctor.builder().name("Dr. Williams").specialization("Pediatrics").build());

        // 2. Create Slots for Dr. Smith
        scheduleService.createSlot(d1.getId(), LocalTime.of(9, 0), LocalTime.of(10, 0), 2);
        scheduleService.createSlot(d1.getId(), LocalTime.of(10, 0), LocalTime.of(11, 0), 2);

        // 3. Create Slots for Dr. Jones
        scheduleService.createSlot(d2.getId(), LocalTime.of(9, 0), LocalTime.of(10, 0), 5);

        // 4. Create Slots for Dr. Williams
        scheduleService.createSlot(d3.getId(), LocalTime.of(14, 0), LocalTime.of(15, 0), 5);

        System.out.println("Doctors and Slots initialized.");

        // 5. Simulate Token Allocations for Dr. Smith (Capacity 2 per slot)
        System.out.println("Allocating tokens for Dr. Smith...");
        Token t1 = tokenService.allocateToken("Alice", d1.getId(), Priority.ONLINE, TokenSource.ONLINE);
        Token t2 = tokenService.allocateToken("Bob", d1.getId(), Priority.WALK_IN, TokenSource.WALK_IN);
        
        // Slot 1 is now full (Alice, Bob). Next token should go to Slot 2.
        Token t3 = tokenService.allocateToken("Charlie", d1.getId(), Priority.FOLLOW_UP, TokenSource.FOLLOW_UP);
        System.out.println("Allocated T1, T2 in Slot 1, T3 in Slot 2.");

        // 6. Simulate Priority Bumping
        // Dr. Smith Slot 1 is full (Alice - ONLINE, Bob - WALK_IN). 
        // A PAID_PRIORITY patient arrives. Alice (ONLINE) should be bumped.
        System.out.println("Simulating priority bumping...");
        Token t4 = tokenService.allocateToken("David (Priority)", d1.getId(), Priority.PAID_PRIORITY, TokenSource.PAID_PRIORITY);
        System.out.println("David allocated. Checking if Alice was bumped to Slot 2...");

        // 7. Simulate Emergency
        System.out.println("Simulating emergency insertion...");
        Token emg = tokenService.insertEmergencyToken("Eve (Emergency)", d1.getId());
        System.out.println("Emergency token generated: " + emg.getTokenNumber());

        // 8. Simulate Cancellation and No-show
        System.out.println("Simulating cancellation and no-show...");
        tokenService.cancelToken(t2.getId()); // Bob cancels
        tokenService.markNoShow(t3.getId()); // Charlie no-show
        System.out.println("Bob cancelled, Charlie marked as no-show.");

        // 9. Simulate Doctor Delay
        System.out.println("Simulating doctor delay...");
        scheduleService.handleDoctorDelay(d1.getId(), 30);
        System.out.println("Dr. Smith delayed by 30 mins.");

        // 10. Display Final State for Dr. Smith
        List<Slot> smithSchedule = scheduleService.getDoctorSchedule(d1.getId());
        for (Slot slot : smithSchedule) {
            System.out.println("Slot: " + slot.getStartTime() + " - " + slot.getEndTime() + 
                               " | Occupancy: " + slot.getCurrentOccupancy() + "/" + slot.getMaxCapacity());
            List<Token> tokens = tokenService.getTokensForSlot(slot.getId());
            for (Token t : tokens) {
                System.out.println("  - Token: " + t.getTokenNumber() + " | Patient: " + t.getPatientName() + 
                                   " | Priority: " + t.getPriority() + " | Status: " + t.getStatus());
            }
        }

        System.out.println("--- Simulation Complete ---");
    }
}
