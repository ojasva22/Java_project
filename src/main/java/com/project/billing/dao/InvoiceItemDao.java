package com.example.billing.dao;

import com.example.billing.model.InvoiceItem;
import com.example.billing.util.DataAccessException;
import java.sql.Connection;
import java.util.List;

public interface InvoiceItemDao {
    List<InvoiceItem> findByInvoiceId(Long invoiceId, Connection conn) throws DataAccessException;
    void insert(InvoiceItem item, Connection conn) throws DataAccessException;
    void deleteByInvoiceId(Long invoiceId, Connection conn) throws DataAccessException;
}
