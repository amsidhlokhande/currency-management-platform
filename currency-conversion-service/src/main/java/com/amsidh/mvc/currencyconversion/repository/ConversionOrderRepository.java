package com.amsidh.mvc.currencyconversion.repository;

import com.amsidh.mvc.currencyconversion.entity.ConversionOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConversionOrderRepository extends JpaRepository<ConversionOrder, Long> {

    Optional<ConversionOrder> findByOrderId(String orderId);
}
