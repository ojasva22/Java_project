package com.example.billing.dao;

import com.example.billing.model.Payment;
import com.example.billing.util.DataAccessException;
import java.sql.*;
import java.util.List;


public class JdbcPaymentDao implements PaymentDao {
    
    @Override
    public Payment findById(Long id, Connection conn) throws DataAccessException {
        String sql = "SELECT id, invoice_id, payment_date, amount, method, reference_number FROM PAYMENT WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToPayment(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error finding payment by id: " + id, e);
        }
    }
    
    @Override
    public List<Payment> findByInvoiceId(Long invoiceId, Connection conn) throws DataAccessException {
        String sql = "SELECT id, invoice_id, payment_date, amount, method, reference_number FROM PAYMENT WHERE invoice_id = ? ORDER BY payment_date DESC";
        List<Payment> payments = new java.util.ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, invoiceId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    payments.add(mapRowToPayment(rs));
                }
                return payments;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error finding payments by invoice id: " + invoiceId, e);
        }
    }
    
    @Override
    public Long insert(Payment payment, Connection conn) throws DataAccessException {
        String sql = "INSERT INTO PAYMENT (invoice_id, payment_date, amount, method, reference_number) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, payment.getInvoiceId());
            stmt.setDate(2, Date.valueOf(payment.getPaymentDate()));
            stmt.setBigDecimal(3, payment.getAmount());
            stmt.setString(4, payment.getMethod());
            stmt.setString(5, payment.getReferenceNumber());
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
                throw new DataAccessException("Failed to get generated payment id");
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error inserting payment", e);
        }
    }
    
    private Payment mapRowToPayment(ResultSet rs) throws SQLException {
        Payment payment = new Payment();
        payment.setId(rs.getLong("id"));
        payment.setInvoiceId(rs.getLong("invoice_id"));
        
        Date paymentDate = rs.getDate("payment_date");
        if (paymentDate != null) {
            payment.setPaymentDate(paymentDate.toLocalDate());
        }
        
        payment.setAmount(rs.getBigDecimal("amount"));
        payment.setMethod(rs.getString("method"));
        payment.setReferenceNumber(rs.getString("reference_number"));
        return payment;
    }
}

