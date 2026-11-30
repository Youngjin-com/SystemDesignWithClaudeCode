package io.auction.inbox.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InboxRepository extends JpaRepository<InboxJpo, String> {
    //
    Optional<InboxJpo> queryByMessageId(String messageId);
    Optional<InboxJpo> queryFirstByRelayedAndSkippedOrderByTimeAsc(boolean relayed, boolean skipped);
}
