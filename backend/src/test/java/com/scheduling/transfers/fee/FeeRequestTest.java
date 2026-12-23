package com.scheduling.transfers.fee;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import org.junit.jupiter.api.Test;

class FeeRequestTest {

    private static final ZoneId BUSINESS_ZONE = ZoneId.of("America/Sao_Paulo");

    @Test
    void usesTheBusinessDayWhenUtcIsAlreadyTomorrow() {
        // 01:00 do dia 24 em UTC ainda é 22:00 do dia 23 no Brasil
        Clock clock = Clock.fixed(Instant.parse("2026-12-24T01:00:00Z"), BUSINESS_ZONE);

        assertThat(requestFor(LocalDate.of(2026, 12, 23), clock).daysUntilTransfer()).isZero();
    }

    @Test
    void countsCalendarDaysInsteadOf24HourPeriods() {
        // 02:59 do dia 24 em UTC é 23:59 do dia 23 no Brasil
        Clock clock = Clock.fixed(Instant.parse("2026-12-24T02:59:00Z"), BUSINESS_ZONE);

        assertThat(requestFor(LocalDate.of(2026, 12, 24), clock).daysUntilTransfer()).isEqualTo(1);
    }

    private static FeeRequest requestFor(LocalDate transferDate, Clock clock) {
        return new FeeRequest(BigDecimal.TEN, transferDate, ZonedDateTime.now(clock));
    }
}
