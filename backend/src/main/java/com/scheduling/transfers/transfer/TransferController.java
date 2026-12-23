package com.scheduling.transfers.transfer;

import java.util.List;
import java.util.stream.Collectors;

import javax.validation.Valid;

import com.scheduling.transfers.transfer.dto.DateRangeResponse;
import com.scheduling.transfers.transfer.dto.SimulationRequest;
import com.scheduling.transfers.transfer.dto.SimulationResponse;
import com.scheduling.transfers.transfer.dto.TransferRequest;
import com.scheduling.transfers.transfer.dto.TransferResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    private final TransferService service;

    public TransferController(TransferService service) {
        this.service = service;
    }

    @GetMapping("/date-range")
    public DateRangeResponse findDateRange() {
        return service.findDateRange();
    }

    @PostMapping("/simulation")
    public SimulationResponse simulate(@Valid @RequestBody SimulationRequest request) {
        return new SimulationResponse(request.getAmount(), service.simulateFee(request));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransferResponse schedule(@Valid @RequestBody TransferRequest request) {
        return TransferResponse.from(service.schedule(request));
    }

    @GetMapping
    public List<TransferResponse> findAll() {
        return service.findAll().stream()
                .map(TransferResponse::from)
                .collect(Collectors.toList());
    }
}
