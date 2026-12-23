package com.scheduling.transfers.transfer.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import com.scheduling.transfers.transfer.Transfer;

public class TransferResponse {

    private final Long id;
    private final String sourceAccount;
    private final String destinationAccount;
    private final BigDecimal amount;
    private final BigDecimal fee;
    private final FeeRuleResponse feeRule;
    private final BigDecimal totalAmount;
    private final LocalDate transferDate;
    private final Instant scheduledAt;

    private TransferResponse(Transfer transfer) {
        this.id = transfer.getId();
        this.sourceAccount = transfer.getSourceAccount();
        this.destinationAccount = transfer.getDestinationAccount();
        this.amount = transfer.getAmount();
        this.fee = transfer.getFee();
        this.feeRule = FeeRuleResponse.from(transfer.getFeeRule());
        this.totalAmount = transfer.getAmount().add(transfer.getFee());
        this.transferDate = transfer.getTransferDate();
        this.scheduledAt = transfer.getScheduledAt();
    }

    public static TransferResponse from(Transfer transfer) {
        return new TransferResponse(transfer);
    }

    public Long getId() {
        return id;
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

    public BigDecimal getFee() {
        return fee;
    }

    public FeeRuleResponse getFeeRule() {
        return feeRule;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public LocalDate getTransferDate() {
        return transferDate;
    }

    public Instant getScheduledAt() {
        return scheduledAt;
    }
}
