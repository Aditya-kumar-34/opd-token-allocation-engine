package com.opd.tokenengine.repository;

import com.opd.tokenengine.model.Slot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SlotRepository extends JpaRepository<Slot, Long> {
    List<Slot> findByDoctorIdOrderByStartTimeAsc(Long doctorId);
}
