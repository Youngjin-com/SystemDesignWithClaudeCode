package io.auction.passport.stream;

import io.auction.passport.command.DeletePassport;
import io.auction.passport.service.PassportService;
import io.auction.user.event.UserLeaved;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class UserStreamPassportHandler {
  //
  private static final Logger logger = LoggerFactory.getLogger(UserStreamPassportHandler.class);
  //
  private final PassportService passportService;

  public UserStreamPassportHandler(PassportService passportService) {
    //
    this.passportService = passportService;
  }

  /**
   * 시용자를 삭제하면 인증도 삭제한다.
   * @param event
   */
  @EventListener
  public void on(UserLeaved event) {
    //
    logger.info("UserStreamPassportHandler.on(UserLeaved)");

    DeletePassport command = new DeletePassport(event.getUserId());
    this.passportService.deletePassport(command);
  }
  
}
