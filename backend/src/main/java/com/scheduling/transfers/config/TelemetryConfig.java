package com.scheduling.transfers.config;

import java.util.Collection;
import java.util.stream.Collectors;

import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.contrib.sampler.RuleBasedRoutingSampler;
import io.opentelemetry.sdk.autoconfigure.spi.AutoConfigurationCustomizerProvider;
import io.opentelemetry.sdk.common.CompletableResultCode;
import io.opentelemetry.sdk.trace.data.DelegatingSpanData;
import io.opentelemetry.sdk.trace.data.SpanData;
import io.opentelemetry.sdk.trace.export.SpanExporter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TelemetryConfig {

    private static final AttributeKey<String> URL_PATH = AttributeKey.stringKey("url.path");

    @Bean
    public AutoConfigurationCustomizerProvider telemetryCustomizer() {
        return customizer -> customizer
                // O Render chama esta rota o tempo todo para saber se a API está no ar, e isso esconderia o uso real.
                // A abertura da tela continua visível pela consulta ao extrato
                .addSamplerCustomizer((sampler, config) -> RuleBasedRoutingSampler.builder(SpanKind.SERVER, sampler)
                        .drop(URL_PATH, "^/api/transfers/date-range$")
                        .build())
                .addSpanExporterCustomizer((exporter, config) -> new AddressRemovingExporter(exporter));
    }

    // O OpenTelemetry registra o IP de quem acessa, e não há configuração para desligar isso. Removendo antes do envio
    // pois o IP é um dado pessoal, e não é preciso saber quem é a pessoa para entender como o sistema é usado
    static class AddressRemovingExporter implements SpanExporter {

        private final SpanExporter delegate;

        AddressRemovingExporter(SpanExporter delegate) {
            this.delegate = delegate;
        }

        @Override
        public CompletableResultCode export(Collection<SpanData> spans) {
            return delegate.export(spans.stream().map(SpanWithoutAddress::new).collect(Collectors.toList()));
        }

        @Override
        public CompletableResultCode flush() {
            return delegate.flush();
        }

        @Override
        public CompletableResultCode shutdown() {
            return delegate.shutdown();
        }
    }

    private static class SpanWithoutAddress extends DelegatingSpanData {

        private final Attributes attributes;

        SpanWithoutAddress(SpanData span) {
            super(span);
            this.attributes = span.getAttributes().toBuilder()
                    .removeIf(key -> key.getKey().equals("client.address") || key.getKey().startsWith("network.peer."))
                    .build();
        }

        @Override
        public Attributes getAttributes() {
            return attributes;
        }
    }
}
