package io.auction.preliminary.service;

import io.auction.outbox.Outbox;
import io.auction.paging.Pagination;
import io.auction.preliminary.aggregate.Preliminary;
import io.auction.preliminary.aggregate.SecretState;
import io.auction.preliminary.command.*;
import io.auction.preliminary.event.*;
import io.auction.preliminary.exception.EmailAlreadyExistsException;
import io.auction.preliminary.query.QueryPreliminaries;
import io.auction.preliminary.store.PreliminaryStore;
import io.auction.schedule.aggregate.Schedule;
import io.auction.schedule.service.ScheduleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
@Transactional
public class PreliminaryService {
  //
  private static final Logger logger = LoggerFactory.getLogger(PreliminaryService.class);
  //
  private final PreliminaryStore preliminaryStore;
  //
  private final ScheduleService scheduleService;
  private final Outbox outbox;

  public PreliminaryService(PreliminaryStore preliminaryStore,
                            ScheduleService scheduleService,
                            Outbox outbox) {
      //
      this.preliminaryStore = preliminaryStore;
      this.scheduleService = scheduleService;
      this.outbox = outbox;
  }

  /**
   * 예비 사용자를 등록한다.
   * @param command
   * @return
   */
  public String createPreliminary(CreatePreliminary command) {
    //
    if (this.preliminaryStore.existsEmail(command.getEmail())) {
        throw new EmailAlreadyExistsException(command.getEmail());
    }

    String preliminaryId = this.preliminaryStore.createIdentifier();
    command.setPreliminaryId(preliminaryId);

    Preliminary preliminary = new Preliminary(command);
    this.preliminaryStore.create(preliminary);

    Schedule schedule = new Schedule(new SecretExpired(preliminary.getPreliminaryId()),
          new Date(preliminary.getSecret().getExpireTime()),
          preliminary.getPreliminaryId());
    this.scheduleService.schedule(schedule);


      this.outbox.publish(new PreliminaryCreated(preliminary.getPreliminaryId(),
            preliminary.getEmail(), preliminary.getName(),
            preliminary.getSecret().getValue(), preliminary.getSecret().getExpireTime()));

    return preliminaryId;
  }

  /**
   * 인증된 예비사용자를 등록한다.
   * @param command
   * @return
   */
  public String createVerifiedPreliminary(CreateVerifiedPreliminary command) {
      //
      if (this.preliminaryStore.existsEmail(command.getEmail())) {
          throw new EmailAlreadyExistsException(command.getEmail());
      }

      String preliminaryId = this.preliminaryStore.createIdentifier();
      command.setPreliminaryId(preliminaryId);

      Preliminary preliminary = new Preliminary(command);
      this.preliminaryStore.create(preliminary);

      this.outbox.publish(new PreliminaryVerified(preliminary.getPreliminaryId(),
          preliminary.getEmail(), preliminary.getName()));

      return preliminaryId;
  }

  /**
   * 인증코드이 올바른 이메일임을 확인한다.
   * @param command
   */
  public void verifyPreliminary(VerifyPreliminary command) {
    //
    Preliminary preliminary = this.preliminaryStore.queryEmailPreliminary(command.getEmail());
    preliminary.verifySecret(command);
    this.preliminaryStore.update(preliminary);

    this.outbox.publish(new PreliminaryVerified(preliminary.getPreliminaryId(),
        preliminary.getEmail(), preliminary.getName()));
  }

  /**
   * 인증코드을 만료시킨다.
   * @param command
   */
  public void expireSecret(ExpireSecret command) {
      //
      if (!this.preliminaryStore.exists(command.getPreliminaryId())) {
          return;
      }

      Preliminary preliminary = this.preliminaryStore.query(command.getPreliminaryId());
      if (preliminary.getSecret().getState() != SecretState.Ready) {
          return;
      }

      preliminary.expireSecret(command);
      this.preliminaryStore.update(preliminary);
  }

  /**
   * 새로운 인증코드을 발송한다.
   * @param command
   */
  public void reissuePreliminarySecret(ReissuePreliminarySecret command) {
      //
      Preliminary preliminary = this.preliminaryStore.queryEmailPreliminary(command.getEmail());
      preliminary.reissueSecret(command);
      this.preliminaryStore.update(preliminary);

      this.outbox.publish(new SecretReissued(preliminary.getPreliminaryId(),
          preliminary.getEmail(), preliminary.getName(),
          preliminary.getSecret().getValue(), preliminary.getSecret().getExpireTime()));
  }

  /**
   * 예비사용자를 삭제한다.
   * @param command
   */
  public void deletePreliminary(DeletePreliminary command) {
      //
      this.preliminaryStore.delete(command.getPreliminaryId());
      this.outbox.publish(new PreliminaryDeleted(command.getPreliminaryId()));
  }

    /**
     * 예비사용자를 조회한다.
     * @param query
     * @return
     */
  public Pagination<Preliminary> queryPreliminaries(QueryPreliminaries query) {
      //
      return this.preliminaryStore.queryPreliminaries(query);
  }
}
