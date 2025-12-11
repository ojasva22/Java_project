package com.example.billing.util;

import java.math.BigDecimal;

public class Validator {

    public static void validateCustomerName(String name) throws ValidationException {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Customer name is required");
        }
    }

    public static void validateMobileNumber(String mobileNumber) throws ValidationException {
        if (mobileNumber == null || mobileNumber.trim().isEmpty()) {
            throw new ValidationException("Mobile number is required");
        }
        String cleaned = mobileNumber.trim().replaceAll("[^0-9]", "");
        if (cleaned.length() < 10 || cleaned.length() > 15) {
            throw new ValidationException("Mobile number must be between 10 and 15 digits");
        }
    }

    public static void validateProductName(String name) throws ValidationException {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Product name is required");
        }
    }

    public static void validatePrice(BigDecimal price) throws ValidationException {
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Price must be a non-negative number");
        }
    }

    public static void validateQuantity(Integer quantity) throws ValidationException {
        if (quantity == null || quantity <= 0) {
            throw new ValidationException("Quantity must be greater than 0");
        }
    }

    public static void validateTaxRate(BigDecimal taxRate) throws ValidationException {
        if (taxRate == null || taxRate.compareTo(BigDecimal.ZERO) < 0 || taxRate.compareTo(new BigDecimal("100")) > 0) {
            throw new ValidationException("Tax rate must be between 0 and 100");
        }
    }

    public static void validatePaymentAmount(BigDecimal amount) throws ValidationException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Payment amount must be greater than 0");
        }
    }
}
