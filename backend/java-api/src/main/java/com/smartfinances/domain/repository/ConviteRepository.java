package com.smartfinances.domain.repository;

import com.smartfinances.domain.Convite;
import com.smartfinances.domain.ConviteStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConviteRepository extends JpaRepository<Convite, Long> {

    List<Convite> findByInvitedByOrderByCriadoEmDesc(String invitedBy);

    List<Convite> findByInvitedByInOrderByCriadoEmDesc(List<String> inviterIds);

    Optional<Convite> findFirstByEmailIgnoreCaseAndStatusOrderByCriadoEmDesc(
            String email, ConviteStatus status);

    Optional<Convite> findByIdAndInvitedByIn(Long id, List<String> inviterIds);
}
