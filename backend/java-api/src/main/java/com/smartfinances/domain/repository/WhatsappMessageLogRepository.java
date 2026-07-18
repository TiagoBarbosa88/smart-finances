package com.smartfinances.domain.repository;

import com.smartfinances.domain.WhatsappMessageLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WhatsappMessageLogRepository extends JpaRepository<WhatsappMessageLog, Long> {
}
