package com.smartfinances.domain.repository;

import com.smartfinances.domain.Profile;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfileRepository extends JpaRepository<Profile, String> {

    Optional<Profile> findByEmailIgnoreCase(String email);

    List<Profile> findByWorkspaceId(String workspaceId);

    boolean existsByEmailIgnoreCase(String email);
}
