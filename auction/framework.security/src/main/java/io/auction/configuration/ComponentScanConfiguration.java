package io.auction.configuration;

import io.auction.configuration.security.SecurityConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurationPackage;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackageClasses = SecurityConfiguration.class)
@AutoConfigurationPackage()
public class ComponentScanConfiguration {
    //
}

