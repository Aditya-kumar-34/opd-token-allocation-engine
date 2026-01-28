package com.opd.tokenengine.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Slot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    private LocalTime startTime;
    private LocalTime endTime;
    private int maxCapacity;
    private int currentOccupancy;
    private boolean isDelayed;
    private int delayMinutes;
}
