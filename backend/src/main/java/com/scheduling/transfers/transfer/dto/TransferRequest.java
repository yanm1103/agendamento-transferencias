package com.scheduling.transfers.transfer.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.OptBoolean;
import io.swagger.v3.oas.annotations.media.Schema;

public class TransferRequest {

    private static final String ACCOUNT_PATTERN = "\\d{10}";

    @NotNull(message = "Informe a conta de origem")
    @Pattern(regexp = ACCOUNT_PATTERN, message = "A conta de origem deve ter 10 dígitos")
    @Schema(example = "0012345678")
    private final String sourceAccount;

    @NotNull(message = "Informe a conta de destino")
    @Pattern(regexp = ACCOUNT_PATTERN, message = "A conta de destino deve ter 10 dígitos")
    @Schema(example = "9876543210")
    private final String destinationAccount;

    @NotNull(message = "Informe o valor da transferência")
    @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero")
    @Digits(integer = 13, fraction = 2, message = "O valor deve ter no máximo 13 dígitos inteiros e 2 casas decimais")
    @Schema(example = "1000.00")
    private final BigDecimal amount;

    @NotNull(message = "Informe a data da transferência")
    private final LocalDate transferDate;

    // Recebendo a taxa que o usuário viu na simulação só para comparar, nunca para gravar, pois ela pode mudar
    // até a confirmação. Por exemplo, simular às 23:59 e confirmar às 00:01
    @NotNull(message = "Informe a taxa exibida na simulação")
    @Schema(example = "28.00")
    private final BigDecimal expectedFee;

    // Aceitando só a data pura (2026-12-25) aqui pois, por padrão, uma data com hora e fuso também seria aceita,
    // e o fuso seria descartado sem aviso, podendo agendar para o dia errado
    public TransferRequest(
            String sourceAccount,
            String destinationAccount,
            BigDecimal amount,
            @JsonFormat(pattern = "uuuu-MM-dd", lenient = OptBoolean.FALSE) LocalDate transferDate,
            BigDecimal expectedFee) {
        this.sourceAccount = sourceAccount;
        this.destinationAccount = destinationAccount;
        this.amount = amount;
        this.transferDate = transferDate;
        this.expectedFee = expectedFee;
    }

    public String getSourceAccount() {
        return sourceAccount;
    }

    public String getDestinationAccount() {
        return destinationAccount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getTransferDate() {
        return transferDate;
    }

    public BigDecimal getExpectedFee() {
        return expectedFee;
    }
}
