package com.scheduling.transfers.transfer;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import javax.persistence.Column;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.scheduling.transfers.fee.CalculatedFee;
import com.scheduling.transfers.fee.FeeRule;

@Entity
@Table(name = "transfers")
public class Transfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Usando String invés de número aqui pois a conta é um identificador, e um número perderia os zeros à esquerda.
    // Por exemplo, 0012345678 viraria 12345678
    @Column(nullable = false, length = 10)
    private String sourceAccount;

    @Column(nullable = false, length = 10)
    private String destinationAccount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    // Gravando a taxa calculada invés de recalcular na consulta aqui pois a tabela de taxas pode mudar,
    // e isso não deve alterar o que já foi agendado
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal fee;

    @Embedded
    private FeeRule feeRule;

    // Usando LocalDate aqui pois é um dia do calendário, sem hora. Converter entre fusos poderia mudar o dia
    @Column(nullable = false)
    private LocalDate transferDate;

    // Usando Instant aqui pois é um momento exato, que não depende do fuso do servidor nem do usuário
    @Column(nullable = false)
    private Instant scheduledAt;

    // A restrição única fica no banco pois só ele barra duas tentativas que chegam ao mesmo tempo. A coluna aceita
    // nulo pois a chave é opcional, e vários nulos não contam como repetidos
    @Column(unique = true, length = 36)
    private String idempotencyKey;

    // O JPA exige um construtor sem argumentos para montar o objeto a partir do banco
    protected Transfer() {
    }

    public Transfer(String sourceAccount, String destinationAccount, BigDecimal amount, CalculatedFee fee,
                    LocalDate transferDate, Instant scheduledAt, String idempotencyKey) {
        this.sourceAccount = sourceAccount;
        this.destinationAccount = destinationAccount;
        this.amount = amount;
        this.fee = fee.getAmount();
        this.feeRule = fee.getRule();
        this.transferDate = transferDate;
        this.scheduledAt = scheduledAt;
        this.idempotencyKey = idempotencyKey;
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

    public FeeRule getFeeRule() {
        return feeRule;
    }

    public LocalDate getTransferDate() {
        return transferDate;
    }

    public Instant getScheduledAt() {
        return scheduledAt;
    }
}
