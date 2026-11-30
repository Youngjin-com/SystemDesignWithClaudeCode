package io.auction.outbox.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OutboxRepository extends JpaRepository<OutboxJpo, String> {
    //
    Optional<OutboxJpo> queryByMessageId(String messageId);
    Optional<OutboxJpo> queryFirstByRelayedAndSkippedOrderByTimeAsc(boolean relayed, boolean skipped);
}
