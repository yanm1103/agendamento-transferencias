package com.scheduling.transfers.config;

import java.io.IOException;
import java.util.UUID;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestIdFilter extends OncePerRequestFilter {

    static final String HEADER = "X-Request-Id";
    static final String MDC_KEY = "requestId";

    private static final Logger log = LoggerFactory.getLogger(RequestIdFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        // Gerando o identificador aqui invés de aceitar um enviado pelo cliente pois ele vai para os logs, e o cliente
        // poderia repetir um identificador ou escrever o que quisesse neles
        String requestId = UUID.randomUUID().toString();
        response.setHeader(HEADER, requestId);
        MDC.put(MDC_KEY, requestId);
        try {
            chain.doFilter(request, response);
        } catch (ServletException | IOException | RuntimeException exception) {
            // O Tomcat registra o erro completo só depois deste filtro, quando o identificador já foi removido. Sem esta
            // linha, não daria para chegar ao erro a partir do identificador
            log.error("Request failed: {}", exception.toString());
            throw exception;
        } finally {
            // O servidor reaproveita as threads, então sem remover aqui o identificador apareceria em logs que não são
            // desta requisição
            MDC.remove(MDC_KEY);
        }
    }
}
