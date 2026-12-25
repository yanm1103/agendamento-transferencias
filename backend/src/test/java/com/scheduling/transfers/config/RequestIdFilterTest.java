package com.scheduling.transfers.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class RequestIdFilterTest {

    private final RequestIdFilter filter = new RequestIdFilter();
    private final MockHttpServletRequest request = new MockHttpServletRequest();
    private final MockHttpServletResponse response = new MockHttpServletResponse();

    @Test
    void usesTheSameIdInTheLogsAndInTheResponse() throws Exception {
        AtomicReference<String> idDuringRequest = new AtomicReference<>();

        filter.doFilter(request, response, (req, res) -> idDuringRequest.set(MDC.get(RequestIdFilter.MDC_KEY)));

        assertThat(idDuringRequest.get()).isNotBlank().isEqualTo(response.getHeader(RequestIdFilter.HEADER));
        assertThat(MDC.get(RequestIdFilter.MDC_KEY)).isNull();
    }

    @Test
    void ignoresTheIdSentByTheClient() throws Exception {
        request.addHeader(RequestIdFilter.HEADER, "from-client");

        filter.doFilter(request, response, (req, res) -> { });

        assertThat(response.getHeader(RequestIdFilter.HEADER)).isNotBlank().isNotEqualTo("from-client");
    }

    @Test
    void removesTheIdWhenTheRequestFails() {
        IllegalStateException failure = new IllegalStateException("failure");

        assertThatThrownBy(() -> filter.doFilter(request, response, (req, res) -> {
            throw failure;
        })).isSameAs(failure);

        assertThat(MDC.get(RequestIdFilter.MDC_KEY)).isNull();
    }
}
