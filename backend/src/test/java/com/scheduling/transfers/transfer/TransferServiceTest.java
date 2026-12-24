package com.scheduling.transfers.transfer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.scheduling.transfers.fee.FeeBracket;
import com.scheduling.transfers.fee.FeeCalculator;
import com.scheduling.transfers.fee.FeeProperties;
import com.scheduling.transfers.transfer.dto.TransferRequest;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

class TransferServiceTest {

    // 22:00 do dia 23 no Brasil, quando já é dia 24 em UTC
    private static final Instant NOW = Instant.parse("2026-12-24T01:00:00Z");
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 23);

    private final TransferRepository repository = mock(TransferRepository.class);
    private final FeeProperties feeProperties = new FeeProperties(List.of(
            new FeeBracket(0, 0, new BigDecimal("3.00"), new BigDecimal("2.5"))));
    private final TransferService service = new TransferService(
            repository,
            new FeeCalculator(feeProperties),
            feeProperties,
            Clock.fixed(NOW, ZoneId.of("America/Sao_Paulo")));

    @Test
    void savesTheCalculatedFeeAndTheExactMoment() {
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Transfer transfer = service.schedule(request("0000000002", "28.0"), null);

        assertThat(transfer.getFee()).isEqualTo("28.00");
        assertThat(transfer.getScheduledAt()).isEqualTo(NOW);
    }

    @Test
    void rejectsWhenTheFeeIsNotTheOneShownToTheUser() {
        assertThatExceptionOfType(FeeChangedException.class)
                .isThrownBy(() -> service.schedule(request("0000000002", "12.00"), null));
        verify(repository, never()).save(any());
    }

    @Test
    void rejectsTheSameAccount() {
        assertThatExceptionOfType(SameAccountException.class)
                .isThrownBy(() -> service.schedule(request("0000000001", "28.00"), null));
        verify(repository, never()).save(any());
    }

    @Test
    void returnsTheSavedTransferEvenIfTheFeeChangedBeforeTheRetry() {
        UUID key = UUID.randomUUID();
        Transfer saved = savedTransfer();
        when(repository.findByIdempotencyKey(key.toString())).thenReturn(Optional.of(saved));

        assertThat(service.schedule(request("0000000002", "12.00"), key)).isSameAs(saved);
        verify(repository, never()).save(any());
    }

    @Test
    void returnsTheSavedTransferWhenAnotherAttemptSavesFirst() {
        UUID key = UUID.randomUUID();
        Transfer saved = savedTransfer();
        when(repository.findByIdempotencyKey(key.toString())).thenReturn(Optional.empty(), Optional.of(saved));
        when(repository.save(any())).thenThrow(new DataIntegrityViolationException("duplicate key"));

        assertThat(service.schedule(request("0000000002", "28.00"), key)).isSameAs(saved);
    }

    private Transfer savedTransfer() {
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        Transfer transfer = service.schedule(request("0000000002", "28.00"), null);
        reset(repository);
        return transfer;
    }

    private static TransferRequest request(String destinationAccount, String expectedFee) {
        return new TransferRequest("0000000001", destinationAccount, new BigDecimal("1000.00"), TODAY,
                new BigDecimal(expectedFee));
    }
}
