package com.amsidh.mvc.currencyconversion.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RateUpdatedEvent {
    private String eventId;
    private String from;
    private String to;
    private BigDecimal conversionMultiple;
    private LocalDateTime timestamp;
    private String correlationId;
}
