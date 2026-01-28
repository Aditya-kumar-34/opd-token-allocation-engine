package com.opd.tokenengine.controller;

import com.opd.tokenengine.dto.TokenRequest;
import com.opd.tokenengine.model.Token;
import com.opd.tokenengine.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tokens")
@RequiredArgsConstructor
public class TokenController {

    private final TokenService tokenService;

    @PostMapping
    public ResponseEntity<Token> allocateToken(@RequestBody TokenRequest request) {
        return ResponseEntity.ok(tokenService.allocateToken(
                request.getPatientName(),
                request.getDoctorId(),
                request.getPriority(),
                request.getSource()
        ));
    }

    @PostMapping("/emergency")
    public ResponseEntity<Token> insertEmergencyToken(@RequestBody TokenRequest request) {
        return ResponseEntity.ok(tokenService.insertEmergencyToken(
                request.getPatientName(),
                request.getDoctorId()
        ));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelToken(@PathVariable Long id) {
        tokenService.cancelToken(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/no-show")
    public ResponseEntity<Void> markNoShow(@PathVariable Long id) {
        tokenService.markNoShow(id);
        return ResponseEntity.ok().build();
    }
}
