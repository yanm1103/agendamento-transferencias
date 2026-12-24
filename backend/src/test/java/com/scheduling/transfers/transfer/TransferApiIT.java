package com.scheduling.transfers.transfer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Collections;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
class TransferApiIT {

    private static final String KEY = "3b241101-e2bb-4255-8caf-4136c566a962";

    @TestConfiguration
    static class FixedClockConfig {

        // 22:00 do dia 23 no Brasil, quando já é dia 24 em UTC
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(Instant.parse("2026-12-24T01:00:00Z"), ZoneId.of("America/Sao_Paulo"));
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TransferRepository repository;

    @BeforeEach
    void clearDatabase() {
        repository.deleteAll();
    }

    @Test
    void informsTheDatesThatHaveAnApplicableFee() throws Exception {
        mockMvc.perform(get("/api/transfers/date-range"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstDate").value("2026-12-23"))
                .andExpect(jsonPath("$.lastDate").value("2027-02-11"));
    }

    @Test
    void simulatesWithoutSaving() throws Exception {
        send("/api/transfers/simulation", "{'amount': 1000.00, 'transferDate': '2026-12-23'}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fee").value(28.00))
                .andExpect(jsonPath("$.feeRule.fixedAmount").value(3.00))
                .andExpect(jsonPath("$.feeRule.percentage").value(2.5))
                .andExpect(jsonPath("$.totalAmount").value(1028.00));

        expectSavedTransfers(0);
    }

    @Test
    void schedulesAndListsMostRecentFirst() throws Exception {
        schedule("0012345678", "0000000002", "2026-12-23", "28.00").andExpect(status().isCreated());
        schedule("0012345678", "0000000003", "2027-01-02", "12.00")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber());

        mockMvc.perform(get("/api/transfers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].sourceAccount").value("0012345678"))
                .andExpect(jsonPath("$[0].destinationAccount").value("0000000003"))
                .andExpect(jsonPath("$[0].amount").value(1000.00))
                .andExpect(jsonPath("$[0].fee").value(12.00))
                .andExpect(jsonPath("$[0].feeRule.fromDay").value(1))
                .andExpect(jsonPath("$[0].feeRule.toDay").value(10))
                .andExpect(jsonPath("$[0].feeRule.fixedAmount").value(12.00))
                .andExpect(jsonPath("$[0].totalAmount").value(1012.00))
                .andExpect(jsonPath("$[0].transferDate").value("2027-01-02"))
                .andExpect(jsonPath("$[0].scheduledAt").value("2026-12-24T01:00:00Z"))
                .andExpect(jsonPath("$[1].destinationAccount").value("0000000002"));
    }

    @Test
    void rejectsDateWithoutApplicableFee() throws Exception {
        // 51 dias depois do agendamento
        schedule("0000000001", "0000000002", "2027-02-12", "0.00")
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("NO_APPLICABLE_FEE"));

        expectSavedTransfers(0);
    }

    @Test
    void rejectsPastDate() throws Exception {
        schedule("0000000001", "0000000002", "2026-12-22", "0.00")
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("NO_APPLICABLE_FEE"));
    }

    @Test
    void rejectsSameAccount() throws Exception {
        schedule("0000000001", "0000000001", "2026-12-23", "28.00")
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("SAME_ACCOUNT"));
    }

    @Test
    void rejectsFeeDifferentFromTheOneShown() throws Exception {
        schedule("0000000001", "0000000002", "2026-12-23", "0.00")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("FEE_CHANGED"));

        expectSavedTransfers(0);
    }

    @Test
    void savesOnlyOnceWhenTheSameAttemptIsRepeated() throws Exception {
        scheduleWithKey(KEY, "0000000002").andExpect(status().isCreated());
        scheduleWithKey(KEY, "0000000002")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(repository.findAll().get(0).getId()));

        expectSavedTransfers(1);
    }

    @Test
    void savesEqualTransfersWhenTheyAreDifferentAttempts() throws Exception {
        scheduleWithKey(KEY, "0000000002").andExpect(status().isCreated());
        scheduleWithKey("7f0c2a52-6d0b-4f1e-8a55-0d8f7b1f3c11", "0000000002").andExpect(status().isCreated());
        scheduleWithKey(null, "0000000002").andExpect(status().isCreated());
        scheduleWithKey(null, "0000000002").andExpect(status().isCreated());

        expectSavedTransfers(4);
    }

    @Test
    void savesOnlyOnceWhenAttemptsArriveTogether() throws Exception {
        int attempts = 8;
        ExecutorService executor = Executors.newFixedThreadPool(attempts);
        try {
            Callable<Integer> attempt =
                    () -> scheduleWithKey(KEY, "0000000002").andReturn().getResponse().getStatus();
            for (Future<Integer> status : executor.invokeAll(Collections.nCopies(attempts, attempt))) {
                assertThat(status.get()).isEqualTo(201);
            }
        } finally {
            executor.shutdown();
        }

        expectSavedTransfers(1);
    }

    @Test
    void rejectsAKeyAlreadyUsedForAnotherTransfer() throws Exception {
        scheduleWithKey(KEY, "0000000002").andExpect(status().isCreated());
        scheduleWithKey(KEY, "0000000003")
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("IDEMPOTENCY_KEY_REUSED"));

        expectSavedTransfers(1);
    }

    @Test
    void rejectsAnInvalidKey() throws Exception {
        scheduleWithKey("abc", "0000000002")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_IDEMPOTENCY_KEY"));
    }

    @Test
    void reportsEveryInvalidField() throws Exception {
        send("/api/transfers", "{'sourceAccount': '123', 'destinationAccount': '12345678AB', 'amount': 0}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_FIELDS"))
                .andExpect(jsonPath("$.fields.sourceAccount").exists())
                .andExpect(jsonPath("$.fields.destinationAccount").exists())
                .andExpect(jsonPath("$.fields.amount").exists())
                .andExpect(jsonPath("$.fields.transferDate").exists())
                .andExpect(jsonPath("$.fields.expectedFee").exists());
    }

    // 30 de fevereiro não existe, e não pode ser ajustado sozinho para outro dia
    @ParameterizedTest
    @ValueSource(strings = {"2026-12-24T01:00:00Z", "2027-02-30", "24/12/2026"})
    void rejectsAnythingButAPlainExistingDate(String date) throws Exception {
        send("/api/transfers/simulation", "{'amount': 1000.00, 'transferDate': '" + date + "'}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_BODY"));
        schedule("0000000001", "0000000002", date, "28.00")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_BODY"));
    }

    private ResultActions schedule(String source, String destination, String date, String expectedFee)
            throws Exception {
        return send("/api/transfers", transferJson(source, destination, date, expectedFee));
    }

    private ResultActions scheduleWithKey(String key, String destination) throws Exception {
        MockHttpServletRequestBuilder request =
                jsonPost("/api/transfers", transferJson("0000000001", destination, "2026-12-23", "28.00"));
        return mockMvc.perform(key == null ? request : request.header("Idempotency-Key", key));
    }

    private static String transferJson(String source, String destination, String date, String expectedFee) {
        return String.format(
                "{'sourceAccount': '%s', 'destinationAccount': '%s', 'amount': 1000.00, "
                        + "'transferDate': '%s', 'expectedFee': %s}",
                source, destination, date, expectedFee);
    }

    private ResultActions send(String path, String json) throws Exception {
        return mockMvc.perform(jsonPost(path, json));
    }

    private static MockHttpServletRequestBuilder jsonPost(String path, String json) {
        return post(path)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.replace('\'', '"'));
    }

    private void expectSavedTransfers(int count) throws Exception {
        mockMvc.perform(get("/api/transfers")).andExpect(jsonPath("$", hasSize(count)));
    }
}
