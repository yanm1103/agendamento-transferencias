package com.scheduling.transfers.fee;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Component;

@Component
public class FeeCalculator {

    private static final int CURRENCY_SCALE = 2;

    private final FeeProperties properties;

    public FeeCalculator(FeeProperties properties) {
        this.properties = properties;
    }

    public BigDecimal calculate(FeeRequest request) {
        FeeBracket bracket = findBracket(request.daysUntilTransfer());
        BigDecimal percentageFee = request.getAmount()
                .multiply(bracket.getPercentage())
                .movePointLeft(2);

        // Arredondando só no final pois arredondar a cada etapa acumularia diferenças de centavos.
        // HALF_UP é o arredondamento que as pessoas esperam: 0,125 vira 0,13
        return bracket.getFixedAmount()
                .add(percentageFee)
                .setScale(CURRENCY_SCALE, RoundingMode.HALF_UP);
    }

    private FeeBracket findBracket(long days) {
        return properties.getBrackets().stream()
                .filter(bracket -> bracket.covers(days))
                .findFirst()
                .orElseThrow(() -> new NoApplicableFeeException(days));
    }
}
