package com.example.billing.dao;

import com.example.billing.model.Payment;
import com.example.billing.util.DataAccessException;
import java.sql.Connection;
import java.util.List;

public interface PaymentDao {
    Payment findById(Long id, Connection conn) throws DataAccessException;
    List<Payment> findByInvoiceId(Long invoiceId, Connection conn) throws DataAccessException;
    Long insert(Payment payment, Connection conn) throws DataAccessException;
}

