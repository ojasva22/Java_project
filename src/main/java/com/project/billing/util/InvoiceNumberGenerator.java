package com.example.billing.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class InvoiceNumberGenerator {
    private static final DateTimeFormatter YEAR_FORMATTER = DateTimeFormatter.ofPattern("yyyy");

    public static String generateInvoiceNumber(int sequenceNumber) {
        String year = LocalDate.now().format(YEAR_FORMATTER);
        return String.format("INV-%s-%04d", year, sequenceNumber);
    }
}
