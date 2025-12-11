package com.example.billing.dao;

import com.example.billing.model.Invoice;
import com.example.billing.util.DataAccessException;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JdbcInvoiceDao implements InvoiceDao {

    @Override
    public Invoice findById(Long id, Connection conn) throws DataAccessException {
        String sql = "SELECT id, invoice_number, customer_id, status, invoice_date, due_date, " +
                     "subtotal_amount, tax_amount, discount_amount, total_amount, amount_paid, " +
                     "created_at, updated_at FROM INVOICE WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToInvoice(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error finding invoice by id: " + id, e);
        }
    }

    @Override
    public Invoice findByInvoiceNumber(String invoiceNumber, Connection conn) throws DataAccessException {
        String sql = "SELECT id, invoice_number, customer_id, status, invoice_date, due_date, " +
                     "subtotal_amount, tax_amount, discount_amount, total_amount, amount_paid, " +
                     "created_at, updated_at FROM INVOICE WHERE invoice_number = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, invoiceNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToInvoice(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error finding invoice by number: " + invoiceNumber, e);
        }
    }

    @Override
    public List<Invoice> findAll(Connection conn) throws DataAccessException {
        String sql = "SELECT id, invoice_number, customer_id, status, invoice_date, due_date, " +
                     "subtotal_amount, tax_amount, discount_amount, total_amount, amount_paid, " +
                     "created_at, updated_at FROM INVOICE ORDER BY invoice_date DESC, id DESC";
        List<Invoice> invoices = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                invoices.add(mapRowToInvoice(rs));
            }
            return invoices;
        } catch (SQLException e) {
            throw new DataAccessException("Error finding all invoices", e);
        }
    }

    @Override
    public List<Invoice> findByCustomerId(Long customerId, Connection conn) throws DataAccessException {
        String sql = "SELECT id, invoice_number, customer_id, status, invoice_date, due_date, " +
                     "subtotal_amount, tax_amount, discount_amount, total_amount, amount_paid, " +
                     "created_at, updated_at FROM INVOICE WHERE customer_id = ? ORDER BY invoice_date DESC";
        List<Invoice> invoices = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    invoices.add(mapRowToInvoice(rs));
                }
                return invoices;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error finding invoices by customer id: " + customerId, e);
        }
    }

    @Override
    public List<Invoice> findByDateRange(LocalDate startDate, LocalDate endDate, Connection conn) throws DataAccessException {
        String sql = "SELECT id, invoice_number, customer_id, status, invoice_date, due_date, " +
                     "subtotal_amount, tax_amount, discount_amount, total_amount, amount_paid, " +
                     "created_at, updated_at FROM INVOICE WHERE invoice_date BETWEEN ? AND ? ORDER BY invoice_date DESC";
        List<Invoice> invoices = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    invoices.add(mapRowToInvoice(rs));
                }
                return invoices;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error finding invoices by date range", e);
        }
    }

    @Override
    public Long insert(Invoice invoice, Connection conn) throws DataAccessException {
        String sql = "INSERT INTO INVOICE (invoice_number, customer_id, status, invoice_date, due_date, " +
                     "subtotal_amount, tax_amount, discount_amount, total_amount, amount_paid) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, invoice.getInvoiceNumber());
            stmt.setLong(2, invoice.getCustomerId());
            stmt.setString(3, invoice.getStatus());
            stmt.setDate(4, Date.valueOf(invoice.getInvoiceDate()));
            if (invoice.getDueDate() != null) {
                stmt.setDate(5, Date.valueOf(invoice.getDueDate()));
            } else {
                stmt.setNull(5, Types.DATE);
            }
            stmt.setBigDecimal(6, invoice.getSubtotalAmount());
            stmt.setBigDecimal(7, invoice.getTaxAmount());
            stmt.setBigDecimal(8, invoice.getDiscountAmount());
            stmt.setBigDecimal(9, invoice.getTotalAmount());
            stmt.setBigDecimal(10, invoice.getAmountPaid());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
                throw new DataAccessException("Failed to get generated invoice id");
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error inserting invoice", e);
        }
    }

    @Override
    public void update(Invoice invoice, Connection conn) throws DataAccessException {
        String sql = "UPDATE INVOICE SET status = ?, amount_paid = ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, invoice.getStatus());
            stmt.setBigDecimal(2, invoice.getAmountPaid());
            stmt.setLong(3, invoice.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error updating invoice", e);
        }
    }

    @Override
    public int getNextSequenceNumber(Connection conn) throws DataAccessException {

        String sql = "SELECT COUNT(*) FROM INVOICE WHERE invoice_number LIKE ?";
        String yearPrefix = "INV-" + java.time.Year.now().getValue() + "-%";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, yearPrefix);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) + 1;
                }
                return 1;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error getting next invoice sequence number", e);
        }
    }

    private Invoice mapRowToInvoice(ResultSet rs) throws SQLException {
        Invoice invoice = new Invoice();
        invoice.setId(rs.getLong("id"));
        invoice.setInvoiceNumber(rs.getString("invoice_number"));
        invoice.setCustomerId(rs.getLong("customer_id"));
        invoice.setStatus(rs.getString("status"));

        Date invoiceDate = rs.getDate("invoice_date");
        if (invoiceDate != null) {
            invoice.setInvoiceDate(invoiceDate.toLocalDate());
        }

        Date dueDate = rs.getDate("due_date");
        if (dueDate != null) {
            invoice.setDueDate(dueDate.toLocalDate());
        }

        invoice.setSubtotalAmount(rs.getBigDecimal("subtotal_amount"));
        invoice.setTaxAmount(rs.getBigDecimal("tax_amount"));
        invoice.setDiscountAmount(rs.getBigDecimal("discount_amount"));
        invoice.setTotalAmount(rs.getBigDecimal("total_amount"));
        invoice.setAmountPaid(rs.getBigDecimal("amount_paid"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            invoice.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            invoice.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return invoice;
    }
}
