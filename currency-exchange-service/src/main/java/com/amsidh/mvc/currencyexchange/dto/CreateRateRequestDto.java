package com.amsidh.mvc.currencyexchange.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateRateRequestDto {

    @NotNull(message = "{validation.fromCurrency.notNull}")
    @Pattern(regexp = "^[A-Z]{3}$", message = "{validation.fromCurrency.pattern}")
    private String from;

    @NotNull(message = "{validation.toCurrency.notNull}")
    @Pattern(regexp = "^[A-Z]{3}$", message = "{validation.toCurrency.pattern}")
    private String to;

    @NotNull(message = "{validation.rate.notNull}")
    @DecimalMin(value = "0.0001", message = "{validation.rate.min}")
    private BigDecimal conversionMultiple;
}
