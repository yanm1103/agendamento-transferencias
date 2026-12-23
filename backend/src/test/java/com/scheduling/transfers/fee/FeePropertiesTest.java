package com.scheduling.transfers.fee;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

class FeePropertiesTest {

    @Test
    void acceptsAdjacentBrackets() {
        FeeProperties properties = new FeeProperties(List.of(bracket(0, 0), bracket(1, 10)));

        assertThat(properties.getBrackets()).hasSize(2);
    }

    @Test
    void rejectsOverlappingBrackets() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new FeeProperties(List.of(bracket(1, 10), bracket(10, 20))))
                .withMessageContaining("1-10 and 10-20");
    }

    @Test
    void rejectsEmptyBrackets() {
        assertThatIllegalArgumentException().isThrownBy(() -> new FeeProperties(List.of()));
    }

    @Test
    void rejectsInvertedDayRange() {
        assertThatIllegalArgumentException().isThrownBy(() -> bracket(10, 1));
    }

    private static FeeBracket bracket(int fromDay, int toDay) {
        return new FeeBracket(fromDay, toDay, BigDecimal.ZERO, BigDecimal.ONE);
    }
}
