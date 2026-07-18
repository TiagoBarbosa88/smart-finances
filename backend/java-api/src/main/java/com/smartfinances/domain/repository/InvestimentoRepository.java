package com.smartfinances.domain.repository;

import com.smartfinances.domain.Investimento;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvestimentoRepository extends JpaRepository<Investimento, Long> {

    List<Investimento> findByUserIdOrderByDataDesc(String userId);

    Optional<Investimento> findByIdAndUserId(Long id, String userId);
}
