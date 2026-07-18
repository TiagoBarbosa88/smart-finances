package com.smartfinances.domain.repository;

import com.smartfinances.domain.WhatsappSession;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WhatsappSessionRepository extends JpaRepository<WhatsappSession, String> {
    List<WhatsappSession> findByUserId(String userId);
}
