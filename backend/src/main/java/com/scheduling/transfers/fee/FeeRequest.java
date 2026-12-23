package com.scheduling.transfers.fee;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public final class FeeRequest {

    private final BigDecimal amount;
    private final LocalDate transferDate;

    // Usando data e hora com fuso invés de só a data aqui pois uma regra futura pode depender do horário.
    // Por exemplo, "agendamentos até 15h têm outra taxa"
    private final ZonedDateTime scheduledAt;

    public FeeRequest(BigDecimal amount, LocalDate transferDate, ZonedDateTime scheduledAt) {
        this.amount = Objects.requireNonNull(amount, "amount is required");
        this.transferDate = Objects.requireNonNull(transferDate, "transferDate is required");
        this.scheduledAt = Objects.requireNonNull(scheduledAt, "scheduledAt is required");
    }

    // Contando dias de calendário invés de períodos de 24 horas aqui pois, para o usuário, agendar às 23h
    // para o dia seguinte é "1 dia", mesmo faltando só 1 hora
    public long daysUntilTransfer() {
        return ChronoUnit.DAYS.between(scheduledAt.toLocalDate(), transferDate);
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getTransferDate() {
        return transferDate;
    }

    public ZonedDateTime getScheduledAt() {
        return scheduledAt;
    }
}
