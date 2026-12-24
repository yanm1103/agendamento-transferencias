package com.scheduling.transfers.transfer;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.validation.Valid;

import com.scheduling.transfers.transfer.dto.DateRangeResponse;
import com.scheduling.transfers.transfer.dto.SimulationRequest;
import com.scheduling.transfers.transfer.dto.SimulationResponse;
import com.scheduling.transfers.transfer.dto.TransferRequest;
import com.scheduling.transfers.transfer.dto.TransferResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Transferências")
@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    private final TransferService service;

    public TransferController(TransferService service) {
        this.service = service;
    }

    @Operation(summary = "Informa a primeira e a última data com taxa aplicável")
    @GetMapping("/date-range")
    public DateRangeResponse findDateRange() {
        return service.findDateRange();
    }

    @Operation(summary = "Calcula a taxa sem agendar")
    @PostMapping("/simulation")
    public SimulationResponse simulate(@Valid @RequestBody SimulationRequest request) {
        return new SimulationResponse(request.getAmount(), service.simulateFee(request));
    }

    @Operation(summary = "Agenda uma transferência",
            description = "Envie em expectedFee a taxa recebida na simulação. Se ela tiver mudado, a resposta é 409.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransferResponse schedule(
            @Valid @RequestBody TransferRequest request,
            @Parameter(description = "Identifica a tentativa. Repetir a mesma chave devolve o agendamento já gravado, "
                    + "sem criar outro.")
            @RequestHeader(name = "Idempotency-Key", required = false) UUID idempotencyKey) {
        return TransferResponse.from(service.schedule(request, idempotencyKey));
    }

    @Operation(summary = "Lista todos os agendamentos, do mais recente para o mais antigo")
    @GetMapping
    public List<TransferResponse> findAll() {
        return service.findAll().stream()
                .map(TransferResponse::from)
                .collect(Collectors.toList());
    }
}
