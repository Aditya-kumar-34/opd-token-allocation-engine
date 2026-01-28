package com.opd.tokenengine.dto;

import lombok.Data;
import java.time.LocalTime;

@Data
public class SlotRequest {
    private Long doctorId;
    private LocalTime startTime;
    private LocalTime endTime;
    private int maxCapacity;
}
