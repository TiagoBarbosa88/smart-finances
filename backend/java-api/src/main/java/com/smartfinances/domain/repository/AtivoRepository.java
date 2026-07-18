package com.smartfinances.domain.repository;

import com.smartfinances.domain.Ativo;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AtivoRepository extends JpaRepository<Ativo, Long> {

    List<Ativo> findByUserId(String userId);

    Optional<Ativo> findByIdAndUserId(Long id, String userId);

    Optional<Ativo> findByUserIdAndTicker(String userId, String ticker);
}
