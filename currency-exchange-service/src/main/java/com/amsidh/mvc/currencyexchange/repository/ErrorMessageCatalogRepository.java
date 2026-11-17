package com.amsidh.mvc.currencyexchange.repository;

import com.amsidh.mvc.currencyexchange.entity.ErrorMessageCatalog;
import com.amsidh.mvc.currencyexchange.entity.ErrorMessageCatalogId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ErrorMessageCatalogRepository extends JpaRepository<ErrorMessageCatalog, ErrorMessageCatalogId> {

    Optional<ErrorMessageCatalog> findByIdServiceNameAndIdErrorCodeAndIdLanguageCode(
            String serviceName, String errorCode, String languageCode);
}
