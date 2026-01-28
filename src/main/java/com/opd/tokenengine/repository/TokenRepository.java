package com.opd.tokenengine.repository;

import com.opd.tokenengine.model.Token;
import com.opd.tokenengine.model.TokenStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TokenRepository extends JpaRepository<Token, Long> {
    List<Token> findBySlotIdAndStatus(Long slotId, TokenStatus status);
    List<Token> findBySlotId(Long slotId);
}
