package com.opd.tokenengine.service;

import com.opd.tokenengine.model.*;
import com.opd.tokenengine.repository.SlotRepository;
import com.opd.tokenengine.repository.TokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TokenService {

    private final TokenRepository tokenRepository;
    private final SlotRepository slotRepository;

    @Transactional
    public Token allocateToken(String patientName, Long doctorId, Priority priority, TokenSource source) {
        List<Slot> slots = slotRepository.findByDoctorIdOrderByStartTimeAsc(doctorId);
        
        // Find a slot that can accommodate the patient
        for (Slot slot : slots) {
            if (slot.getCurrentOccupancy() < slot.getMaxCapacity()) {
                return createTokenInSlot(patientName, slot, priority, source);
            }
        }

        // If all slots are full, try to bump a lower priority patient from the first available slot
        for (Slot slot : slots) {
            Token bumpedToken = findLowestPriorityTokenLowerThan(slot, priority);
            if (bumpedToken != null) {
                Token newToken = createTokenInSlot(patientName, slot, priority, source);
                reallocateBumpedToken(bumpedToken);
                return newToken;
            }
        }

        // If still no space, throw exception or put in a "Global Waitlist" (for simplicity, we'll throw for now)
        throw new RuntimeException("No slots available for this doctor today, even with prioritization.");
    }

    @Transactional
    public Token insertEmergencyToken(String patientName, Long doctorId) {
        // Emergency overrides capacity. Insert into the current/next available slot.
        List<Slot> slots = slotRepository.findByDoctorIdOrderByStartTimeAsc(doctorId);
        Slot targetSlot = slots.get(0); // For simulation, we'll pick the first slot or a "Current Slot"
        
        Token token = Token.builder()
                .tokenNumber("EMG-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase())
                .patientName(patientName)
                .slot(targetSlot)
                .priority(Priority.EMERGENCY)
                .source(TokenSource.EMERGENCY)
                .status(TokenStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();
        
        targetSlot.setCurrentOccupancy(targetSlot.getCurrentOccupancy() + 1);
        slotRepository.save(targetSlot);
        return tokenRepository.save(token);
    }

    @Transactional
    public void cancelToken(Long tokenId) {
        Token token = tokenRepository.findById(tokenId)
                .orElseThrow(() -> new RuntimeException("Token not found"));
        token.setStatus(TokenStatus.CANCELLED);
        Slot slot = token.getSlot();
        slot.setCurrentOccupancy(slot.getCurrentOccupancy() - 1);
        slotRepository.save(slot);
        tokenRepository.save(token);
        
        // Potential for automatic promotion from waitlist if implemented
    }

    @Transactional
    public void markNoShow(Long tokenId) {
        Token token = tokenRepository.findById(tokenId)
                .orElseThrow(() -> new RuntimeException("Token not found"));
        token.setStatus(TokenStatus.NO_SHOW);
        Slot slot = token.getSlot();
        slot.setCurrentOccupancy(slot.getCurrentOccupancy() - 1);
        slotRepository.save(slot);
        tokenRepository.save(token);
    }

    private Token createTokenInSlot(String patientName, Slot slot, Priority priority, TokenSource source) {
        Token token = Token.builder()
                .tokenNumber(source.name().substring(0, 2) + "-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase())
                .patientName(patientName)
                .slot(slot)
                .priority(priority)
                .source(source)
                .status(TokenStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();
        
        slot.setCurrentOccupancy(slot.getCurrentOccupancy() + 1);
        slotRepository.save(slot);
        return tokenRepository.save(token);
    }

    private Token findLowestPriorityTokenLowerThan(Slot slot, Priority newPriority) {
        List<Token> activeTokens = tokenRepository.findBySlotIdAndStatus(slot.getId(), TokenStatus.ACTIVE);
        return activeTokens.stream()
                .filter(t -> t.getPriority().getLevel() < newPriority.getLevel())
                .min(Comparator.comparingInt(t -> t.getPriority().getLevel()))
                .orElse(null);
    }

    private void reallocateBumpedToken(Token token) {
        Slot oldSlot = token.getSlot();
        oldSlot.setCurrentOccupancy(oldSlot.getCurrentOccupancy() - 1);
        slotRepository.save(oldSlot);

        // Try to find a new slot for the bumped patient
        List<Slot> slots = slotRepository.findByDoctorIdOrderByStartTimeAsc(oldSlot.getDoctor().getId());
        boolean reallocated = false;
        for (Slot slot : slots) {
            if (slot.getStartTime().isAfter(oldSlot.getStartTime()) && slot.getCurrentOccupancy() < slot.getMaxCapacity()) {
                token.setSlot(slot);
                slot.setCurrentOccupancy(slot.getCurrentOccupancy() + 1);
                slotRepository.save(slot);
                tokenRepository.save(token);
                reallocated = true;
                break;
            }
        }
        
        if (!reallocated) {
            // If no slot available, mark as cancelled or put on waitlist
            token.setStatus(TokenStatus.CANCELLED);
            tokenRepository.save(token);
            System.out.println("Bumped patient " + token.getPatientName() + " could not be reallocated and was cancelled.");
        }
    }

    public List<Token> getTokensForSlot(Long slotId) {
        return tokenRepository.findBySlotId(slotId);
    }
}
