package io.auction.messaging;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE})
public @interface Event {
  /**
   * topic's name
   * @return
   */
  String topic() default "";

  /**
   * includes rehydration
   * @return
   */
  boolean rehydration() default false;

  /**
   * publish to event broker
   * @return
   */
  boolean propagate() default false;

  /**
   * partition's size
   * @return
   */
  int partitionSize() default 1;
}