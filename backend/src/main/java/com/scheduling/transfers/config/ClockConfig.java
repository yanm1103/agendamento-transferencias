package com.scheduling.transfers.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfig {

    // Usando um Clock com o fuso do negócio invés do fuso do servidor aqui pois na nuvem ele costuma ser UTC.
    // Por exemplo, às 22h no Brasil já é o dia seguinte em UTC, e "hoje" sairia errado
    @Bean
    public Clock businessClock(@Value("${business.time-zone}") ZoneId timeZone) {
        return Clock.system(timeZone);
    }
}
