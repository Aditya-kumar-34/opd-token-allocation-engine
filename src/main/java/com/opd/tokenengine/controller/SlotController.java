package com.opd.tokenengine.controller;

import com.opd.tokenengine.dto.SlotRequest;
import com.opd.tokenengine.model.Slot;
import com.opd.tokenengine.model.Token;
import com.opd.tokenengine.service.ScheduleService;
import com.opd.tokenengine.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/slots")
@RequiredArgsConstructor
public class SlotController {

    private final ScheduleService scheduleService;
    private final TokenService tokenService;

    @PostMapping
    public ResponseEntity<Slot> createSlot(@RequestBody SlotRequest request) {
        return ResponseEntity.ok(scheduleService.createSlot(
                request.getDoctorId(),
                request.getStartTime(),
                request.getEndTime(),
                request.getMaxCapacity()
        ));
    }

    @GetMapping("/{id}/tokens")
    public ResponseEntity<List<Token>> getTokensForSlot(@PathVariable Long id) {
        return ResponseEntity.ok(tokenService.getTokensForSlot(id));
    }
}
