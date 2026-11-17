package com.amsidh.mvc.currencyexchange.repository;

import com.amsidh.mvc.currencyexchange.entity.CurrencyRateTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CurrencyRateRepository extends JpaRepository<CurrencyRateTable, Long> {

    Optional<CurrencyRateTable> findByFromCurrencyAndToCurrency(String fromCurrency, String toCurrency);
}
