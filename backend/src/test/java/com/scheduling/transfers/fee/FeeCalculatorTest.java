package com.scheduling.transfers.fee;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class FeeCalculatorTest {

    private static final ZonedDateTime SCHEDULED_AT =
            ZonedDateTime.of(2026, 12, 23, 10, 0, 0, 0, ZoneId.of("America/Sao_Paulo"));

    private final FeeCalculator calculator = new FeeCalculator(new FeeProperties(List.of(
            bracket(0, 0, "3.00", "2.5"),
            bracket(1, 10, "12.00", "0.0"),
            bracket(11, 20, "0.00", "8.2"),
            bracket(21, 30, "0.00", "6.9"),
            bracket(31, 40, "0.00", "4.7"),
            bracket(41, 50, "0.00", "1.7"))));

    @ParameterizedTest(name = "R$ 1000.00 in {0} day(s) costs {1}")
    @CsvSource({
            "0, 28.00",
            "1, 12.00", "10, 12.00",
            "11, 82.00", "20, 82.00",
            "21, 69.00", "30, 69.00",
            "31, 47.00", "40, 47.00",
            "41, 17.00", "50, 17.00"
    })
    void appliesTheBracketAtItsLimits(int days, BigDecimal expectedFee) {
        assertThat(calculator.calculate(request("1000.00", days)).getAmount()).isEqualTo(expectedFee);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 51})
    void rejectsDaysOutsideEveryBracket(int days) {
        assertThatExceptionOfType(NoApplicableFeeException.class)
                .isThrownBy(() -> calculator.calculate(request("1000.00", days)));
    }

    @Test
    void informsTheRuleThatWasApplied() {
        FeeRule rule = calculator.calculate(request("1000.00", 15)).getRule();

        assertThat(rule.getFromDay()).isEqualTo(11);
        assertThat(rule.getToDay()).isEqualTo(20);
        assertThat(rule.getFixedAmount()).isEqualTo("0.00");
        assertThat(rule.getPercentage()).isEqualTo("8.2");
    }

    @Test
    void roundsHalfUp() {
        // 5,00 x 2,5% = 0,125, que somado aos 3,00 fixos dá 3,125
        assertThat(calculator.calculate(request("5.00", 0)).getAmount()).isEqualTo("3.13");
    }

    private static FeeRequest request(String amount, int days) {
        return new FeeRequest(new BigDecimal(amount), SCHEDULED_AT.toLocalDate().plusDays(days), SCHEDULED_AT);
    }

    private static FeeBracket bracket(int fromDay, int toDay, String fixedAmount, String percentage) {
        return new FeeBracket(fromDay, toDay, new BigDecimal(fixedAmount), new BigDecimal(percentage));
    }
}
