package com.smartfinances.domain.repository;

import com.smartfinances.domain.TargetMeta;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TargetMetaRepository extends JpaRepository<TargetMeta, Long> {

    List<TargetMeta> findByUserId(String userId);

    Optional<TargetMeta> findByIdAndUserId(Long id, String userId);

    Optional<TargetMeta> findByUserIdAndTipo(String userId, String tipo);
}
