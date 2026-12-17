package com.example.investment.api.exception;

import java.util.List;

import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.example.investment.api.dto.response.ErrorResponse;
import com.example.investment.api.dto.response.ValidationErrorResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvestmentApplicationNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleInvestmentApplicationNotFound(InvestmentApplicationNotFoundException ex) {

        log.warn("Investment application not found: {}", ex.getMessage());

        return new ErrorResponse(
                "INVESTMENT_APPLICATION_NOT_FOUND",
                ex.getMessage());
    }

    @ExceptionHandler(InvestmentApplicationIsNotPendingException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleInvestmentApplicationIsNotPending(InvestmentApplicationIsNotPendingException ex) {

        log.warn("Investment application is not pending: {}", ex.getMessage());

        return new ErrorResponse(
                "INVESTMENT_APPLICATION_NOT_PENDING",
                ex.getMessage());
    }

    @ExceptionHandler(TooManyApprovalsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleTooManyApprovals(TooManyApprovalsException ex) {

        log.warn("Too many approvals for application: {}", ex.getMessage());

        return new ErrorResponse(
                "TOO_MANY_APPROVALS",
                ex.getMessage());
    }

    @ExceptionHandler(DuplicateApprovalDecisionException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleDuplicateApprovalDecision(DuplicateApprovalDecisionException ex) {

        log.warn("Too many approvals for application: {}", ex.getMessage());

        return new ErrorResponse(
                "DUPLICATE_APPROVAL_DECISION",
                ex.getMessage());
    }

    @ExceptionHandler(AmountNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleAmountNotValid(AmountNotValidException ex) {

        log.warn("Amount not valid: {}", ex.getMessage());

        return new ErrorResponse(
                "AMOUNT_NOT_VALID",
                ex.getMessage());
    }

    @ExceptionHandler(ConversionRateNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleConversionRateNotFound(ConversionRateNotFoundException ex) {

        log.warn("Conversation rate not found: {}", ex.getMessage());

        return new ErrorResponse(
                "CONVERSION_RATE_NOT_FOUND",
                ex.getMessage());
    }

    @ExceptionHandler(UnknownCurrencyCodeException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleConversionRateNotFound(UnknownCurrencyCodeException ex) {

        log.warn("Unknown currency code: {}", ex.getMessage());

        return new ErrorResponse(
                "UNKOWN_CURRENCY_CODE",
                ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ValidationErrorResponse handleValidation(MethodArgumentNotValidException ex) {

        log.warn("Validation failed: {}", ex.getMessage());

        @SuppressWarnings("null")
        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .toList();

        return new ValidationErrorResponse(errors);
    }

    @ExceptionHandler(TypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleValidation(TypeMismatchException ex) {

        log.warn("Validation failed: {}", ex.getMessage());

        return new ErrorResponse(
                "BAD_REQUEST",
                ex.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleValidation(HttpMessageNotReadableException ex) {

        log.warn("Validation failed: {}", ex.getMessage());

        return new ErrorResponse(
                "BAD_REQUEST",
                ex.getMessage());
    }

    @ExceptionHandler(AuthorizationDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorResponse handleException(AuthorizationDeniedException ex) {

        log.error("Access Denied: {}", ex.getMessage());

        return new ErrorResponse(
                "FORBIDDEN",
                ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse handleException(Exception ex) {

        log.error("Unexpected error", ex);

        return new ErrorResponse(
                "INTERNAL_ERROR",
                "Unexpected server error");
    }
}
