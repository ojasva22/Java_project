package com.example.billing.dao;

import com.example.billing.model.InvoiceItem;
import com.example.billing.util.DataAccessException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class JdbcInvoiceItemDao implements InvoiceItemDao {
    
    @Override
    public List<InvoiceItem> findByInvoiceId(Long invoiceId, Connection conn) throws DataAccessException {
        String sql = "SELECT id, invoice_id, product_id, quantity, unit_price, line_subtotal, " +
                     "tax_rate, tax_amount, discount_amount, line_total FROM INVOICE_ITEM WHERE invoice_id = ?";
        List<InvoiceItem> items = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, invoiceId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRowToInvoiceItem(rs));
                }
                return items;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error finding invoice items by invoice id: " + invoiceId, e);
        }
    }
    
    @Override
    public void insert(InvoiceItem item, Connection conn) throws DataAccessException {
        String sql = "INSERT INTO INVOICE_ITEM (invoice_id, product_id, quantity, unit_price, line_subtotal, " +
                     "tax_rate, tax_amount, discount_amount, line_total) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, item.getInvoiceId());
            stmt.setLong(2, item.getProductId());
            stmt.setInt(3, item.getQuantity());
            stmt.setBigDecimal(4, item.getUnitPrice());
            stmt.setBigDecimal(5, item.getLineSubtotal());
            stmt.setBigDecimal(6, item.getTaxRate());
            stmt.setBigDecimal(7, item.getTaxAmount());
            stmt.setBigDecimal(8, item.getDiscountAmount());
            stmt.setBigDecimal(9, item.getLineTotal());
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    item.setId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error inserting invoice item", e);
        }
    }
    
    @Override
    public void deleteByInvoiceId(Long invoiceId, Connection conn) throws DataAccessException {
        String sql = "DELETE FROM INVOICE_ITEM WHERE invoice_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, invoiceId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error deleting invoice items by invoice id: " + invoiceId, e);
        }
    }
    
    private InvoiceItem mapRowToInvoiceItem(ResultSet rs) throws SQLException {
        InvoiceItem item = new InvoiceItem();
        item.setId(rs.getLong("id"));
        item.setInvoiceId(rs.getLong("invoice_id"));
        item.setProductId(rs.getLong("product_id"));
        item.setQuantity(rs.getInt("quantity"));
        item.setUnitPrice(rs.getBigDecimal("unit_price"));
        item.setLineSubtotal(rs.getBigDecimal("line_subtotal"));
        item.setTaxRate(rs.getBigDecimal("tax_rate"));
        item.setTaxAmount(rs.getBigDecimal("tax_amount"));
        item.setDiscountAmount(rs.getBigDecimal("discount_amount"));
        item.setLineTotal(rs.getBigDecimal("line_total"));
        return item;
    }
}

