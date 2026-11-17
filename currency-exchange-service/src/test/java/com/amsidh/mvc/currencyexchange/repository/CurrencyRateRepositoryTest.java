package com.amsidh.mvc.currencyexchange.repository;

import com.amsidh.mvc.currencyexchange.entity.CurrencyRateTable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class CurrencyRateRepositoryTest {

    @Autowired
    private CurrencyRateRepository repository;

    @Test
    @DisplayName("Should find seeded rate by from and to currency pair")
    void shouldFindRateByFromAndTo() {
        Optional<CurrencyRateTable> result = repository.findByFromCurrencyAndToCurrency("USD", "INR");

        assertThat(result).isPresent();
        assertThat(result.get().getConversionMultiple()).isEqualByComparingTo("84.5000");
    }
}
