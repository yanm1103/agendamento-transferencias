package com.scheduling.transfers.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.ZoneId;

import com.scheduling.transfers.fee.FeeBracket;
import com.scheduling.transfers.fee.FeeProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ApplicationConfigurationIT {

    @Autowired
    private Clock clock;

    @Autowired
    private FeeProperties feeProperties;

    @Test
    void usesTheBusinessTimeZone() {
        assertThat(clock.getZone()).isEqualTo(ZoneId.of("America/Sao_Paulo"));
    }

    @Test
    void loadsTheFeeTable() {
        assertThat(feeProperties.getBrackets())
                .extracting(FeeBracket::getFromDay, FeeBracket::getToDay,
                        bracket -> normalize(bracket.getFixedAmount()), bracket -> normalize(bracket.getPercentage()))
                .containsExactly(
                        tuple(0, 0, "3", "2.5"),
                        tuple(1, 10, "12", "0"),
                        tuple(11, 20, "0", "8.2"),
                        tuple(21, 30, "0", "6.9"),
                        tuple(31, 40, "0", "4.7"),
                        tuple(41, 50, "0", "1.7"));
    }

    // Comparando sem os zeros à direita pois o YAML lê 3.00 como 3.0, que é o mesmo valor
    private static String normalize(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
