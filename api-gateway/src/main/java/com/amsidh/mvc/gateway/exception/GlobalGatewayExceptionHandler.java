package com.amsidh.mvc.gateway.exception;

import com.amsidh.mvc.gateway.dto.CommonErrorResponseDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Component
@Order(-2)
@Slf4j
public class GlobalGatewayExceptionHandler implements ErrorWebExceptionHandler {

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        ServerHttpResponse response = exchange.getResponse();

        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String errorCode = "ERR_GATEWAY_INTERNAL_ERROR";
        String message = ex.getMessage();

        if (ex instanceof ResponseStatusException rse) {
            status = HttpStatus.resolve(rse.getStatusCode().value());
            if (status == null) status = HttpStatus.INTERNAL_SERVER_ERROR;
            if (status == HttpStatus.NOT_FOUND) {
                errorCode = "ERR_GATEWAY_ROUTE_NOT_FOUND";
            } else if (status == HttpStatus.TOO_MANY_REQUESTS) {
                errorCode = "ERR_RATE_LIMIT_EXCEEDED";
                message = "Rate limit exceeded. Request throttled by Gateway.";
            } else if (status == HttpStatus.SERVICE_UNAVAILABLE) {
                errorCode = "ERR_DOWNSTREAM_UNAVAILABLE";
            }
        }

        String correlationId = exchange.getRequest().getHeaders().getFirst("X-Correlation-Id");
        if (correlationId == null) correlationId = "gateway-error";

        CommonErrorResponseDto errorDto = CommonErrorResponseDto.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.name())
                .errorCode(errorCode)
                .message(message != null ? message : "Gateway processing error")
                .service("api-gateway")
                .path(exchange.getRequest().getURI().getPath())
                .correlationId(correlationId)
                .build();

        log.error("Gateway error intercepted [status={}, path={}, error={}]", status.value(), errorDto.getPath(), ex.getMessage());

        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        try {
            byte[] bytes = objectMapper.writeValueAsBytes(errorDto);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        } catch (Exception e) {
            log.error("Failed to serialize gateway error response", e);
            return Mono.error(e);
        }
    }
}
