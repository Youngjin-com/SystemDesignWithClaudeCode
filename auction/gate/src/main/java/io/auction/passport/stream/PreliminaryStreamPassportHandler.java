package io.auction.passport.stream;

import io.auction.passport.command.CreatePassport;
import io.auction.passport.service.PassportService;
import io.auction.preliminary.event.PreliminaryVerified;
import io.auction.util.StringUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class PreliminaryStreamPassportHandler {
  //
  private static final Logger logger = LoggerFactory.getLogger(PreliminaryStreamPassportHandler.class);
  //
  private final PassportService passportService;

  public PreliminaryStreamPassportHandler(PassportService passportService) {
    //
    this.passportService = passportService;
  }

  /**
   * 예비사용자를 인증하면 인증정보를 생성한다.
   * @param event
   */
  @EventListener
  public void on(PreliminaryVerified event) {
    //
    logger.info("PreliminaryStreamPassportHandler.on(PreliminaryVerified )");

    CreatePassport command = new CreatePassport(event.getPreliminaryId(),
            event.getEmail(), event.getName(), StringUtil.empty());
    this.passportService.createPassport(command);
  }

}
