package com.amsidh.mvc.gateway.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

@Component
@Slf4j
public class AsyncIngressQueueFilter implements GlobalFilter, Ordered {

    @Autowired(required = false)
    private KafkaTemplate<String, String> kafkaTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${gateway.async-queue.enabled:true}")
    private boolean asyncQueueEnabled;

    @Value("${gateway.async-queue.topic:currency.conversion.ingress.queue}")
    private String ingressTopic;

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 20;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // Check if asynchronous queuing applies (e.g. order requests or surge queue header)
        boolean isQueueEligible = asyncQueueEnabled
                && request.getMethod() == HttpMethod.POST
                && path.contains("/orders")
                && kafkaTemplate != null;

        if (isQueueEligible) {
            String trackingId = UUID.randomUUID().toString();
            String correlationId = request.getHeaders().getFirst("X-Correlation-Id");
            if (correlationId == null) {
                correlationId = trackingId;
            }

            final String finalCorrelationId = correlationId;

            return DataBufferUtils.join(exchange.getRequest().getBody())
                    .flatMap(dataBuffer -> {
                        byte[] bytes = new byte[dataBuffer.readableByteCount()];
                        dataBuffer.read(bytes);
                        DataBufferUtils.release(dataBuffer);

                        String payload = new String(bytes, StandardCharsets.UTF_8);
                        log.info("Buffering request into Kafka ingress queue [topic={}, trackingId={}]", ingressTopic, trackingId);

                        try {
                            kafkaTemplate.send(ingressTopic, trackingId, payload);
                        } catch (Exception ex) {
                            log.warn("Kafka send error during ingress buffering: {}. Falling back to sync route.", ex.getMessage());
                            return chain.filter(exchange);
                        }

                        ServerHttpResponse response = exchange.getResponse();
                        response.setStatusCode(HttpStatus.ACCEPTED);
                        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
                        response.getHeaders().add("X-Tracking-Id", trackingId);
                        response.getHeaders().add("X-Correlation-Id", finalCorrelationId);

                        Map<String, Object> body = Map.of(
                                "status", 202,
                                "trackingId", trackingId,
                                "message", "Request queued successfully for asynchronous processing",
                                "statusUrl", "/api/v1/orders/status/" + trackingId
                        );

                        try {
                            byte[] responseBytes = objectMapper.writeValueAsBytes(body);
                            DataBuffer buffer = response.bufferFactory().wrap(responseBytes);
                            return response.writeWith(Mono.just(buffer));
                        } catch (Exception ex) {
                            return Mono.error(ex);
                        }
                    });
        }

        return chain.filter(exchange);
    }
}
