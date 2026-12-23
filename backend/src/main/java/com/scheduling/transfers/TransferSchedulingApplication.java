package com.scheduling.transfers;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class TransferSchedulingApplication {

    public static void main(String[] args) {
        SpringApplication.run(TransferSchedulingApplication.class, args);
    }
}
