package com.example.billing.service;

import com.example.billing.config.DatabaseConfig;
import com.example.billing.dao.InvoiceDao;
import com.example.billing.dao.JdbcInvoiceDao;
import com.example.billing.dao.JdbcPaymentDao;
import com.example.billing.dao.PaymentDao;
import com.example.billing.model.Invoice;
import com.example.billing.model.Payment;
import com.example.billing.util.DataAccessException;
import com.example.billing.util.ValidationException;
import com.example.billing.util.Validator;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class PaymentService {
    private static final Logger logger = Logger.getLogger(PaymentService.class.getName());
    private final PaymentDao paymentDao;
    private final InvoiceDao invoiceDao;

    public PaymentService() {
        this.paymentDao = new JdbcPaymentDao();
        this.invoiceDao = new JdbcInvoiceDao();
    }

    public Long addPaymentToInvoice(Payment payment) throws ValidationException, DataAccessException {
        Validator.validatePaymentAmount(payment.getAmount());

        if (payment.getInvoiceId() == null) {
            throw new ValidationException("Invoice ID is required");
        }

        Connection conn = null;
        try {

            conn = DatabaseConfig.getTransactionalConnection();

            Invoice invoice = invoiceDao.findById(payment.getInvoiceId(), conn);
            if (invoice == null) {
                throw new ValidationException("Invoice not found: " + payment.getInvoiceId());
            }

            BigDecimal outstanding = invoice.getTotalAmount().subtract(invoice.getAmountPaid());
            if (payment.getAmount().compareTo(outstanding) > 0) {
                throw new ValidationException("Payment amount (" + payment.getAmount() + 
                    ") exceeds outstanding amount (" + outstanding + ")");
            }

            Long paymentId = paymentDao.insert(payment, conn);

            BigDecimal newAmountPaid = invoice.getAmountPaid().add(payment.getAmount());
            invoice.setAmountPaid(newAmountPaid);

            if (newAmountPaid.compareTo(invoice.getTotalAmount()) >= 0) {
                invoice.setStatus("PAID");
            } else if (newAmountPaid.compareTo(BigDecimal.ZERO) > 0) {
                invoice.setStatus("PARTIALLY_PAID");
            }

            invoiceDao.update(invoice, conn);

            conn.commit();
            logger.info("Payment recorded successfully: " + paymentId);

            return paymentId;

        } catch (SQLException e) {

            if (conn != null) {
                try {
                    conn.rollback();
                    logger.severe("Transaction rolled back due to error: " + e.getMessage());
                } catch (SQLException rollbackEx) {
                    logger.severe("Error during rollback: " + rollbackEx.getMessage());
                }
            }
            throw new DataAccessException("Error recording payment", e);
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

    public List<Payment> getPaymentsByInvoiceId(Long invoiceId) throws DataAccessException {
        try (Connection conn = DatabaseConfig.getConnection()) {
            return paymentDao.findByInvoiceId(invoiceId, conn);
        } catch (SQLException e) {
            throw new DataAccessException("Error finding payments", e);
        }
    }
}
