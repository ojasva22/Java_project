package com.example.billing.dao;

import com.example.billing.model.Invoice;
import com.example.billing.util.DataAccessException;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;

public interface InvoiceDao {
    Invoice findById(Long id, Connection conn) throws DataAccessException;
    Invoice findByInvoiceNumber(String invoiceNumber, Connection conn) throws DataAccessException;
    List<Invoice> findAll(Connection conn) throws DataAccessException;
    List<Invoice> findByCustomerId(Long customerId, Connection conn) throws DataAccessException;
    List<Invoice> findByDateRange(LocalDate startDate, LocalDate endDate, Connection conn) throws DataAccessException;
    Long insert(Invoice invoice, Connection conn) throws DataAccessException;
    void update(Invoice invoice, Connection conn) throws DataAccessException;
    int getNextSequenceNumber(Connection conn) throws DataAccessException;
}
