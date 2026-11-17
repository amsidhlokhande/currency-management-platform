package com.amsidh.mvc.currencyconversion.repository;

import com.amsidh.mvc.currencyconversion.entity.ConversionOrder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class ConversionOrderRepositoryTest {

    @Autowired
    private ConversionOrderRepository repository;

    @Test
    @DisplayName("Should save and find order by orderId")
    void shouldSaveAndFindByOrderId() {
        ConversionOrder order = ConversionOrder.builder()
                .orderId("ORD-TEST-001")
                .customerId("CUST-1001")
                .fromCurrency("USD")
                .toCurrency("INR")
                .quantity(new BigDecimal("100.00"))
                .exchangeRate(new BigDecimal("84.5000"))
                .totalAmount(new BigDecimal("8450.00"))
                .status("COMPLETED")
                .createdAt(LocalDateTime.now())
                .build();
        repository.save(order);

        Optional<ConversionOrder> result = repository.findByOrderId("ORD-TEST-001");
        assertThat(result).isPresent();
        assertThat(result.get().getTotalAmount()).isEqualByComparingTo("8450.00");
    }
}
