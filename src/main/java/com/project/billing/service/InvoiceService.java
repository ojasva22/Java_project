package com.example.billing.service;

import com.example.billing.config.DatabaseConfig;
import com.example.billing.dao.InvoiceDao;
import com.example.billing.dao.InvoiceItemDao;
import com.example.billing.dao.JdbcInvoiceDao;
import com.example.billing.dao.JdbcInvoiceItemDao;
import com.example.billing.model.Invoice;
import com.example.billing.model.InvoiceItem;
import com.example.billing.util.DataAccessException;
import com.example.billing.util.InvoiceNumberGenerator;
import com.example.billing.util.ValidationException;
import com.example.billing.util.Validator;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.logging.Logger;

public class InvoiceService {
    private static final Logger logger = Logger.getLogger(InvoiceService.class.getName());
    private final InvoiceDao invoiceDao;
    private final InvoiceItemDao invoiceItemDao;

    public InvoiceService() {
        this.invoiceDao = new JdbcInvoiceDao();
        this.invoiceItemDao = new JdbcInvoiceItemDao();
    }

    public Long createInvoiceWithItems(Invoice invoice, List<InvoiceItem> items) 
            throws ValidationException, DataAccessException {

        if (invoice.getCustomerId() == null) {
            throw new ValidationException("Customer ID is required");
        }
        if (items == null || items.isEmpty()) {
            throw new ValidationException("Invoice must have at least one item");
        }

        for (InvoiceItem item : items) {
            Validator.validateQuantity(item.getQuantity());
            Validator.validatePrice(item.getUnitPrice());
        }

        Connection conn = null;
        try {

            conn = DatabaseConfig.getTransactionalConnection();

            int sequence = invoiceDao.getNextSequenceNumber(conn);
            String invoiceNumber = InvoiceNumberGenerator.generateInvoiceNumber(sequence);
            invoice.setInvoiceNumber(invoiceNumber);

            if (invoice.getStatus() == null || invoice.getStatus().isEmpty()) {
                invoice.setStatus("ISSUED");
            }

            if (invoice.getInvoiceDate() == null) {
                invoice.setInvoiceDate(LocalDate.now());
            }

            calculateInvoiceTotals(invoice, items);

            Long invoiceId = invoiceDao.insert(invoice, conn);
            invoice.setId(invoiceId);

            for (InvoiceItem item : items) {
                item.setInvoiceId(invoiceId);
                invoiceItemDao.insert(item, conn);
            }

            conn.commit();
            logger.info("Invoice created successfully: " + invoiceNumber);

            return invoiceId;

        } catch (SQLException e) {

            if (conn != null) {
                try {
                    conn.rollback();
                    logger.severe("Transaction rolled back due to error: " + e.getMessage());
                } catch (SQLException rollbackEx) {
                    logger.severe("Error during rollback: " + rollbackEx.getMessage());
                }
            }
            throw new DataAccessException("Error creating invoice with items", e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    logger.severe("Error closing connection: " + e.getMessage());
                }
            }
        }
    }

    private void calculateInvoiceTotals(Invoice invoice, List<InvoiceItem> items) {
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal taxTotal = BigDecimal.ZERO;
        BigDecimal lineItemDiscountTotal = BigDecimal.ZERO;

        BigDecimal invoiceDiscount = invoice.getDiscountAmount() != null ? 
            invoice.getDiscountAmount() : BigDecimal.ZERO;

        for (InvoiceItem item : items) {

            BigDecimal lineSubtotal = item.getUnitPrice().multiply(new BigDecimal(item.getQuantity()));
            item.setLineSubtotal(lineSubtotal);

            BigDecimal lineTax = lineSubtotal.multiply(item.getTaxRate()).divide(new BigDecimal("100"));
            item.setTaxAmount(lineTax);

            BigDecimal lineDiscount = item.getDiscountAmount() != null ? item.getDiscountAmount() : BigDecimal.ZERO;
            item.setDiscountAmount(lineDiscount);

            BigDecimal lineTotal = lineSubtotal.add(lineTax).subtract(lineDiscount);
            item.setLineTotal(lineTotal);

            subtotal = subtotal.add(lineSubtotal);
            taxTotal = taxTotal.add(lineTax);
            lineItemDiscountTotal = lineItemDiscountTotal.add(lineDiscount);
        }

        invoice.setSubtotalAmount(subtotal);
        invoice.setTaxAmount(taxTotal);

        invoice.setDiscountAmount(lineItemDiscountTotal.add(invoiceDiscount));
        invoice.setTotalAmount(subtotal.add(taxTotal).subtract(lineItemDiscountTotal).subtract(invoiceDiscount));
        invoice.setAmountPaid(BigDecimal.ZERO);
    }

    public Invoice findById(Long id) throws DataAccessException {
        try (Connection conn = DatabaseConfig.getConnection()) {
            return invoiceDao.findById(id, conn);
        } catch (SQLException e) {
            throw new DataAccessException("Error finding invoice", e);
        }
    }

    public List<Invoice> findAll() throws DataAccessException {
        try (Connection conn = DatabaseConfig.getConnection()) {
            return invoiceDao.findAll(conn);
        } catch (SQLException e) {
            throw new DataAccessException("Error finding all invoices", e);
        }
    }

    public List<Invoice> findByCustomerId(Long customerId) throws DataAccessException {
        try (Connection conn = DatabaseConfig.getConnection()) {
            return invoiceDao.findByCustomerId(customerId, conn);
        } catch (SQLException e) {
            throw new DataAccessException("Error finding invoices by customer", e);
        }
    }

    public List<Invoice> findByDateRange(LocalDate startDate, LocalDate endDate) throws DataAccessException {
        try (Connection conn = DatabaseConfig.getConnection()) {
            return invoiceDao.findByDateRange(startDate, endDate, conn);
        } catch (SQLException e) {
            throw new DataAccessException("Error finding invoices by date range", e);
        }
    }

    public List<InvoiceItem> getInvoiceItems(Long invoiceId) throws DataAccessException {
        try (Connection conn = DatabaseConfig.getConnection()) {
            return invoiceItemDao.findByInvoiceId(invoiceId, conn);
        } catch (SQLException e) {
            throw new DataAccessException("Error finding invoice items", e);
        }
    }
}
