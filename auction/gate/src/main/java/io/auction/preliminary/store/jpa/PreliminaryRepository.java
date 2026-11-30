package io.auction.preliminary.store.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PreliminaryRepository extends JpaRepository<PreliminaryJpo, String> {
    //
    boolean existsByPreliminaryId(String preliminaryId);
    boolean existsByEmail(String email);
    Optional<PreliminaryJpo> queryByPreliminaryId(String preliminaryId);
    Optional<PreliminaryJpo> queryByEmail(String email);
    void deleteByPreliminaryId(String preliminaryId);
}
