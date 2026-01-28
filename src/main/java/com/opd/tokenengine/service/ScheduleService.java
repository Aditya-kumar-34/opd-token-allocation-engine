package com.opd.tokenengine.service;

import com.opd.tokenengine.model.Doctor;
import com.opd.tokenengine.model.Slot;
import com.opd.tokenengine.repository.DoctorRepository;
import com.opd.tokenengine.repository.SlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final DoctorRepository doctorRepository;
    private final SlotRepository slotRepository;

    public Doctor createDoctor(Doctor doctor) {
        return doctorRepository.save(doctor);
    }

    public Slot createSlot(Long doctorId, LocalTime startTime, LocalTime endTime, int maxCapacity) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));
        
        Slot slot = Slot.builder()
                .doctor(doctor)
                .startTime(startTime)
                .endTime(endTime)
                .maxCapacity(maxCapacity)
                .currentOccupancy(0)
                .isDelayed(false)
                .delayMinutes(0)
                .build();
        
        return slotRepository.save(slot);
    }

    public List<Slot> getDoctorSchedule(Long doctorId) {
        return slotRepository.findByDoctorIdOrderByStartTimeAsc(doctorId);
    }

    @Transactional
    public void handleDoctorDelay(Long doctorId, int delayMinutes) {
        List<Slot> slots = slotRepository.findByDoctorIdOrderByStartTimeAsc(doctorId);
        for (Slot slot : slots) {
            slot.setStartTime(slot.getStartTime().plusMinutes(delayMinutes));
            slot.setEndTime(slot.getEndTime().plusMinutes(delayMinutes));
            slot.setDelayed(true);
            slot.setDelayMinutes(slot.getDelayMinutes() + delayMinutes);
            slotRepository.save(slot);
        }
    }
    
    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }
}
