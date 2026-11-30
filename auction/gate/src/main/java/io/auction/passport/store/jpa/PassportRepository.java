package io.auction.passport.store.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PassportRepository extends JpaRepository<PassportJpo, String> {
    //
    Optional<PassportJpo> queryByEmail(String email);
    Optional<PassportJpo> queryByPassportId(String passportId);
    void deleteByPassportId(String passportId);
}
