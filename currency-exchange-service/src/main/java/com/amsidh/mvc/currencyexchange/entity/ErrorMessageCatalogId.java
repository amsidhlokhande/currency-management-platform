package com.amsidh.mvc.currencyexchange.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorMessageCatalogId implements Serializable {

    @Column(name = "service_name", length = 50)
    private String serviceName;

    @Column(name = "error_code", length = 50)
    private String errorCode;

    @Column(name = "language_code", length = 10)
    private String languageCode;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ErrorMessageCatalogId that = (ErrorMessageCatalogId) o;
        return Objects.equals(serviceName, that.serviceName) &&
                Objects.equals(errorCode, that.errorCode) &&
                Objects.equals(languageCode, that.languageCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(serviceName, errorCode, languageCode);
    }
}
