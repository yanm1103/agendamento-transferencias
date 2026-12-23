package com.scheduling.transfers.fee;

import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Embeddable;

// Copiando a faixa para dentro do agendamento invés de consultar a configuração aqui pois a tabela de taxas pode mudar.
// Por exemplo, um agendamento feito com 8,2% deve continuar mostrando 8,2%, mesmo que a faixa passe a ser 9%
@Embeddable
public class FeeRule {

    @Column(name = "fee_from_day", nullable = false)
    private int fromDay;

    @Column(name = "fee_to_day", nullable = false)
    private int toDay;

    @Column(name = "fee_fixed_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal fixedAmount;

    @Column(name = "fee_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal percentage;

    protected FeeRule() {
    }

    private FeeRule(FeeBracket bracket) {
        this.fromDay = bracket.getFromDay();
        this.toDay = bracket.getToDay();
        this.fixedAmount = bracket.getFixedAmount();
        this.percentage = bracket.getPercentage();
    }

    public static FeeRule from(FeeBracket bracket) {
        return new FeeRule(bracket);
    }

    public int getFromDay() {
        return fromDay;
    }

    public int getToDay() {
        return toDay;
    }

    public BigDecimal getFixedAmount() {
        return fixedAmount;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }
}
