package com.scheduling.transfers.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.sdk.autoconfigure.spi.AutoConfigurationCustomizerProvider;
import io.opentelemetry.sdk.testing.exporter.InMemorySpanExporter;
import io.opentelemetry.sdk.trace.data.SpanData;
import io.opentelemetry.sdk.trace.export.SimpleSpanProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = {
        "otel.sdk.disabled=false", "otel.traces.exporter=none", "otel.logs.exporter=none"})
class TelemetryIT {

    private static final InMemorySpanExporter EXPORTER = InMemorySpanExporter.create();

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private Clock clock;

    @BeforeEach
    void clearSpans() {
        EXPORTER.reset();
    }

    @Test
    void tracesARequestWithoutTheClientAddressOrTheAccounts() throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Forwarded-For", "203.0.113.7");
        String body = String.format("{\"sourceAccount\": \"0012345678\", \"destinationAccount\": \"0087654321\", "
                + "\"amount\": 1000.00, \"transferDate\": \"%s\", \"expectedFee\": 28.00}", LocalDate.now(clock));

        http.postForEntity("/api/transfers", new HttpEntity<>(body, headers), String.class);

        List<SpanData> spans = waitForServerSpan();
        assertThat(spans).extracting(SpanData::getName).contains("POST /api/transfers");
        assertThat(spans).extracting(SpanData::getKind).contains(SpanKind.CLIENT);
        assertThat(spans.toString()).doesNotContain("203.0.113.7", "127.0.0.1", "0012345678", "0087654321");
    }

    @Test
    void ignoresTheHealthCheck() throws Exception {
        http.getForEntity("/api/transfers/date-range", String.class);
        http.getForEntity("/api/transfers", String.class);

        assertThat(waitForServerSpan()).extracting(SpanData::getName)
                .contains("GET /api/transfers")
                .doesNotContain("GET /api/transfers/date-range");
    }

    // O rastro da requisição só termina depois que a resposta já foi enviada
    private static List<SpanData> waitForServerSpan() throws InterruptedException {
        for (int attempt = 0; attempt < 100 && serverSpans().isEmpty(); attempt++) {
            Thread.sleep(50);
        }
        return EXPORTER.getFinishedSpanItems();
    }

    private static List<SpanData> serverSpans() {
        return EXPORTER.getFinishedSpanItems().stream()
                .filter(span -> span.getKind() == SpanKind.SERVER).collect(Collectors.toList());
    }

    @TestConfiguration
    static class InMemoryExporterConfig {

        @Bean
        AutoConfigurationCustomizerProvider inMemoryExporter() {
            return customizer -> customizer.addTracerProviderCustomizer((builder, config) -> builder.addSpanProcessor(
                    SimpleSpanProcessor.create(new TelemetryConfig.AddressRemovingExporter(EXPORTER))));
        }
    }
}
