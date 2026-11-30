package io.auction;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class BidApp {
    //
    public static void main(String[] args) {
        //
        SpringApplication.run(BidApp.class, args);
    }
}
