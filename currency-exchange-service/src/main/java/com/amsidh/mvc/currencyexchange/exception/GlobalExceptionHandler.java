package com.amsidh.mvc.currencyexchange.exception;

import com.amsidh.mvc.currencyexchange.dto.CommonErrorResponseDto;
import com.amsidh.mvc.currencyexchange.service.ErrorCatalogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Locale;

@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class GlobalExceptionHandler {

    private final ErrorCatalogService errorCatalogService;

    @ExceptionHandler(BaseBusinessException.class)
    public ResponseEntity<CommonErrorResponseDto> handleBusinessException(
            BaseBusinessException ex, HttpServletRequest request) {
        Locale currentLocale = LocaleContextHolder.getLocale();
        String localizedMessage = errorCatalogService.resolveMessage(ex.getErrorCode(), currentLocale, ex.getArgs());
        int httpStatus = errorCatalogService.resolveHttpStatus(ex.getErrorCode());
        HttpStatus status = HttpStatus.resolve(httpStatus) != null ? HttpStatus.resolve(httpStatus) : HttpStatus.BAD_REQUEST;

        CommonErrorResponseDto errorDto = buildErrorResponse(status, ex.getErrorCode(), localizedMessage, request.getRequestURI());
        log.warn("Business Exception: [errorCode={}, message={}, locale={}]", ex.getErrorCode(), localizedMessage, currentLocale);
        return ResponseEntity.status(status).body(errorDto);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<CommonErrorResponseDto> handleValidationException(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        Locale currentLocale = LocaleContextHolder.getLocale();
        String errorCode = "ERR_INVALID_CURRENCY_CODE";
        String localizedMessage = errorCatalogService.resolveMessage(errorCode, currentLocale, "Parameters");

        CommonErrorResponseDto errorDto = buildErrorResponse(HttpStatus.BAD_REQUEST, errorCode, localizedMessage, request.getRequestURI());
        log.warn("Validation Exception: [fieldErrors={}]", ex.getBindingResult().getFieldErrors());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDto);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<CommonErrorResponseDto> handleGenericException(
            Exception ex, HttpServletRequest request) {
        Locale currentLocale = LocaleContextHolder.getLocale();
        String errorCode = "ERR_INTERNAL_SERVER_ERROR";
        String localizedMessage = errorCatalogService.resolveMessage(errorCode, currentLocale, ex.getMessage());

        CommonErrorResponseDto errorDto = buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, errorCode, localizedMessage, request.getRequestURI());
        log.error("Unhandled Exception at path: {}", request.getRequestURI(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorDto);
    }

    private CommonErrorResponseDto buildErrorResponse(HttpStatus status, String errorCode, String message, String path) {
        String correlationId = MDC.get("correlationId");
        if (correlationId == null) correlationId = "unknown";

        return CommonErrorResponseDto.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.name())
                .errorCode(errorCode)
                .message(message)
                .service("currency-exchange-service")
                .path(path)
                .correlationId(correlationId)
                .build();
    }
}
