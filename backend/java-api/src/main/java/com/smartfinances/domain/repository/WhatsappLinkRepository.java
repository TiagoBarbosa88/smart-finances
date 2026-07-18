package com.smartfinances.domain.repository;

import com.smartfinances.domain.WhatsappLink;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WhatsappLinkRepository extends JpaRepository<WhatsappLink, String> {

    Optional<WhatsappLink> findByUserId(String userId);

    Optional<WhatsappLink> findByPhoneE164(String phoneE164);

    Optional<WhatsappLink> findByLinkCode(String linkCode);
}
