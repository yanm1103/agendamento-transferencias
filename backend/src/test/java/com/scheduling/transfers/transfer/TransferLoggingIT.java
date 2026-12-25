package com.scheduling.transfers.transfer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.time.Clock;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class TransferLoggingIT {

    private static final String SOURCE = "0012345678";
    private static final String DESTINATION = "0087654321";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private Clock clock;

    @Test
    void logsTheScheduledTransferWithTheRequestIdAndWithoutTheAccounts(CapturedOutput output) throws Exception {
        String requestId = schedule(SOURCE, DESTINATION);

        assertThat(lineWith(output, "Transfer scheduled")).contains(requestId, "fee=28.00", "feeDays=0-0");
        assertThat(output.getAll()).doesNotContain(SOURCE, DESTINATION);
    }

    @Test
    void logsTheCodeOfARejection(CapturedOutput output) throws Exception {
        String requestId = schedule(SOURCE, SOURCE);

        assertThat(lineWith(output, "Request rejected")).contains(requestId, "code=SAME_ACCOUNT");
        assertThat(output.getAll()).doesNotContain(SOURCE);
    }

    @Test
    void logsTheInvalidFieldsWithoutTheirValues(CapturedOutput output) throws Exception {
        String requestId = schedule("abc-invalid", DESTINATION);

        assertThat(lineWith(output, "Request rejected"))
                .contains(requestId, "code=INVALID_FIELDS", "fields=[sourceAccount]");
        assertThat(output.getAll()).doesNotContain("abc-invalid", DESTINATION);
    }

    private String schedule(String source, String destination) throws Exception {
        String body = String.format("{\"sourceAccount\": \"%s\", \"destinationAccount\": \"%s\", \"amount\": 1000.00, "
                + "\"transferDate\": \"%s\", \"expectedFee\": 28.00}", source, destination, LocalDate.now(clock));
        return mockMvc.perform(post("/api/transfers").contentType(MediaType.APPLICATION_JSON).content(body))
                .andReturn().getResponse().getHeader("X-Request-Id");
    }

    private static String lineWith(CapturedOutput output, String text) {
        return output.getAll().lines().filter(line -> line.contains(text)).findFirst().orElse("");
    }
}
