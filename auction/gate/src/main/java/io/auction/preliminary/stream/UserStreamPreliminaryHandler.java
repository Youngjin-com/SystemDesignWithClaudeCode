package io.auction.preliminary.stream;

import io.auction.preliminary.command.DeletePreliminary;
import io.auction.preliminary.service.PreliminaryService;
import io.auction.user.event.UserLeaved;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class UserStreamPreliminaryHandler {
  //
  private static final Logger logger = LoggerFactory.getLogger(UserStreamPreliminaryHandler.class);
  //
  private final PreliminaryService preliminaryService;

  public UserStreamPreliminaryHandler(PreliminaryService preliminaryService) {
    //
    this.preliminaryService = preliminaryService;
  }

  /**
   * 시용자를 삭제하면 예비사용자도 삭제한다.
   * @param event
   */
  @EventListener
  public void on(UserLeaved event) {
    //
    logger.info("UserStreamPreliminaryHandler.on(UserLeaved)");

    DeletePreliminary command = new DeletePreliminary(event.getUserId());
    this.preliminaryService.deletePreliminary(command);
  }
  
}
