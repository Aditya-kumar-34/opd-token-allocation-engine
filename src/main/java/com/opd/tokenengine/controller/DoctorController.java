package com.opd.tokenengine.controller;

import com.opd.tokenengine.model.Doctor;
import com.opd.tokenengine.model.Slot;
import com.opd.tokenengine.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final ScheduleService scheduleService;

    @PostMapping
    public ResponseEntity<Doctor> createDoctor(@RequestBody Doctor doctor) {
        return ResponseEntity.ok(scheduleService.createDoctor(doctor));
    }

    @GetMapping
    public ResponseEntity<List<Doctor>> getAllDoctors() {
        return ResponseEntity.ok(scheduleService.getAllDoctors());
    }

    @GetMapping("/{id}/schedule")
    public ResponseEntity<List<Slot>> getDoctorSchedule(@PathVariable Long id) {
        return ResponseEntity.ok(scheduleService.getDoctorSchedule(id));
    }

    @PostMapping("/{id}/delay")
    public ResponseEntity<Void> handleDoctorDelay(@PathVariable Long id, @RequestParam int minutes) {
        scheduleService.handleDoctorDelay(id, minutes);
        return ResponseEntity.ok().build();
    }
}
