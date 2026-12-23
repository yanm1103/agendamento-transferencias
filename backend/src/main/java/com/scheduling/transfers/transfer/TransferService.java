package com.scheduling.transfers.transfer;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

import com.scheduling.transfers.fee.CalculatedFee;
import com.scheduling.transfers.fee.FeeCalculator;
import com.scheduling.transfers.fee.FeeProperties;
import com.scheduling.transfers.fee.FeeRequest;
import com.scheduling.transfers.transfer.dto.DateRangeResponse;
import com.scheduling.transfers.transfer.dto.SimulationRequest;
import com.scheduling.transfers.transfer.dto.TransferRequest;
import org.springframework.stereotype.Service;

@Service
public class TransferService {

    private final TransferRepository repository;
    private final FeeCalculator feeCalculator;
    private final FeeProperties feeProperties;
    private final Clock clock;

    public TransferService(TransferRepository repository, FeeCalculator feeCalculator,
                           FeeProperties feeProperties, Clock clock) {
        this.repository = repository;
        this.feeCalculator = feeCalculator;
        this.feeProperties = feeProperties;
        this.clock = clock;
    }

    // Calculando a partir das faixas invés de fixar 50 dias aqui pois, se uma faixa nova for criada,
    // o calendário do front acompanha sozinho
    public DateRangeResponse findDateRange() {
        LocalDate today = LocalDate.now(clock);
        return new DateRangeResponse(
                today.plusDays(feeProperties.getFirstDay()), today.plusDays(feeProperties.getLastDay()));
    }

    public CalculatedFee simulateFee(SimulationRequest request) {
        return feeCalculator.calculate(
                new FeeRequest(request.getAmount(), request.getTransferDate(), ZonedDateTime.now(clock)));
    }

    public Transfer schedule(TransferRequest request) {
        if (request.getSourceAccount().equals(request.getDestinationAccount())) {
            throw new SameAccountException();
        }

        // Lendo o relógio uma única vez aqui pois duas leituras poderiam cair em dias diferentes na virada da
        // meia-noite, e a taxa não corresponderia ao momento gravado
        ZonedDateTime now = ZonedDateTime.now(clock);
        CalculatedFee fee = feeCalculator.calculate(
                new FeeRequest(request.getAmount(), request.getTransferDate(), now));

        // Usando compareTo invés de equals aqui pois, em BigDecimal, equals também compara as casas decimais.
        // Por exemplo, 12.0 e 12.00 seriam considerados diferentes
        if (fee.getAmount().compareTo(request.getExpectedFee()) != 0) {
            throw new FeeChangedException(request.getExpectedFee(), fee.getAmount());
        }

        return repository.save(new Transfer(request.getSourceAccount(), request.getDestinationAccount(),
                request.getAmount(), fee, request.getTransferDate(), now.toInstant()));
    }

    public List<Transfer> findAll() {
        return repository.findAllByOrderByScheduledAtDescIdDesc();
    }
}
