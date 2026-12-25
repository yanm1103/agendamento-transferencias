package com.scheduling.transfers.transfer;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.scheduling.transfers.fee.CalculatedFee;
import com.scheduling.transfers.fee.FeeCalculator;
import com.scheduling.transfers.fee.FeeProperties;
import com.scheduling.transfers.fee.FeeRequest;
import com.scheduling.transfers.transfer.dto.DateRangeResponse;
import com.scheduling.transfers.transfer.dto.SimulationRequest;
import com.scheduling.transfers.transfer.dto.TransferRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class TransferService {

    private static final Logger log = LoggerFactory.getLogger(TransferService.class);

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

    // Se a resposta de um agendamento se perder, a pessoa tenta de novo sem saber que ele já foi gravado. Com a mesma
    // chave, a segunda tentativa recebe o agendamento original invés de criar outro
    public Transfer schedule(TransferRequest request, UUID idempotencyKey) {
        if (idempotencyKey == null) {
            return create(request, null);
        }

        // Procurando antes de conferir a taxa pois ela pode ter mudado desde a primeira tentativa, e a pessoa
        // receberia um erro sobre algo que já foi agendado
        String key = idempotencyKey.toString();
        Optional<Transfer> existing = findExisting(request, key);
        if (existing.isPresent()) {
            return existing.get();
        }
        try {
            return create(request, key);
        } catch (DataIntegrityViolationException exception) {
            // Outra tentativa com a mesma chave gravou entre a busca e a gravação
            return findExisting(request, key).orElseThrow(() -> exception);
        }
    }

    private Optional<Transfer> findExisting(TransferRequest request, String key) {
        Optional<Transfer> existing = repository.findByIdempotencyKey(key);
        if (existing.isPresent() && !isSameTransfer(existing.get(), request)) {
            throw new IdempotencyKeyReusedException();
        }
        return existing;
    }

    private static boolean isSameTransfer(Transfer transfer, TransferRequest request) {
        return transfer.getSourceAccount().equals(request.getSourceAccount())
                && transfer.getDestinationAccount().equals(request.getDestinationAccount())
                && transfer.getAmount().compareTo(request.getAmount()) == 0
                && transfer.getTransferDate().equals(request.getTransferDate());
    }

    private Transfer create(TransferRequest request, String idempotencyKey) {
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

        Transfer transfer = repository.save(new Transfer(request.getSourceAccount(), request.getDestinationAccount(),
                request.getAmount(), fee, request.getTransferDate(), now.toInstant(), idempotencyKey));
        // Sem as contas aqui pois são dados do cliente, e os logs costumam ser vistos por mais gente do que o banco.
        // Pelo id, quem tem acesso ao banco encontra o restante
        log.info("Transfer scheduled: id={} fee={} feeDays={}-{}", transfer.getId(), transfer.getFee(),
                fee.getRule().getFromDay(), fee.getRule().getToDay());
        return transfer;
    }

    public List<Transfer> findAll() {
        return repository.findAllByOrderByScheduledAtDescIdDesc();
    }
}
