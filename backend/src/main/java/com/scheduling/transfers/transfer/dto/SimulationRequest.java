package com.scheduling.transfers.transfer.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.OptBoolean;
import io.swagger.v3.oas.annotations.media.Schema;

public class SimulationRequest {

    @NotNull(message = "Informe o valor da transferência")
    @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero")
    @Digits(integer = 13, fraction = 2, message = "O valor deve ter no máximo 13 dígitos inteiros e 2 casas decimais")
    @Schema(example = "1000.00")
    private final BigDecimal amount;

    @NotNull(message = "Informe a data da transferência")
    private final LocalDate transferDate;

    // Aceitando só a data pura (2026-12-25) aqui pois, por padrão, uma data com hora e fuso também seria aceita,
    // e o fuso seria descartado sem aviso, podendo agendar para o dia errado
    public SimulationRequest(
            BigDecimal amount,
            @JsonFormat(pattern = "uuuu-MM-dd", lenient = OptBoolean.FALSE) LocalDate transferDate) {
        this.amount = amount;
        this.transferDate = transferDate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getTransferDate() {
        return transferDate;
    }
}
