package com.example.billing.service;

import com.example.billing.config.DatabaseConfig;
import com.example.billing.dao.InvoiceDao;
import com.example.billing.dao.JdbcInvoiceDao;
import com.example.billing.util.DataAccessException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.logging.Logger;

public class ReportService {
    private static final Logger logger = Logger.getLogger(ReportService.class.getName());

    public ReportService() {
    }

    public TodaySummary getTodaySummary() throws DataAccessException {
        LocalDate today = LocalDate.now();
        String sql = "SELECT COUNT(*) as invoice_count, " +
                     "COALESCE(SUM(total_amount), 0) as total_billed, " +
                     "COALESCE(SUM(tax_amount), 0) as total_tax " +
                     "FROM INVOICE WHERE invoice_date = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, java.sql.Date.valueOf(today));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new TodaySummary(
                        rs.getInt("invoice_count"),
                        rs.getBigDecimal("total_billed"),
                        rs.getBigDecimal("total_tax")
                    );
                }
                return new TodaySummary(0, BigDecimal.ZERO, BigDecimal.ZERO);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error getting today's summary", e);
        }
    }

    public CustomerSummary getCustomerSummary(Long customerId) throws DataAccessException {
        String sql = "SELECT " +
                     "COALESCE(SUM(total_amount), 0) as total_billed, " +
                     "COALESCE(SUM(amount_paid), 0) as total_paid " +
                     "FROM INVOICE WHERE customer_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    BigDecimal totalBilled = rs.getBigDecimal("total_billed");
                    BigDecimal totalPaid = rs.getBigDecimal("total_paid");
                    BigDecimal pending = totalBilled.subtract(totalPaid);
                    return new CustomerSummary(totalBilled, totalPaid, pending);
                }
                return new CustomerSummary(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error getting customer summary", e);
        }
    }

    public static class TodaySummary {
        private final int invoiceCount;
        private final BigDecimal totalBilled;
        private final BigDecimal totalTax;

        public TodaySummary(int invoiceCount, BigDecimal totalBilled, BigDecimal totalTax) {
            this.invoiceCount = invoiceCount;
            this.totalBilled = totalBilled;
            this.totalTax = totalTax;
        }

        public int getInvoiceCount() { return invoiceCount; }
        public BigDecimal getTotalBilled() { return totalBilled; }
        public BigDecimal getTotalTax() { return totalTax; }
    }

    public static class CustomerSummary {
        private final BigDecimal totalBilled;
        private final BigDecimal totalPaid;
        private final BigDecimal pending;

        public CustomerSummary(BigDecimal totalBilled, BigDecimal totalPaid, BigDecimal pending) {
            this.totalBilled = totalBilled;
            this.totalPaid = totalPaid;
            this.pending = pending;
        }

        public BigDecimal getTotalBilled() { return totalBilled; }
        public BigDecimal getTotalPaid() { return totalPaid; }
        public BigDecimal getPending() { return pending; }
    }
}
