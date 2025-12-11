package com.example.billing.ui;

import com.example.billing.model.Invoice;
import com.example.billing.model.Payment;
import com.example.billing.service.CustomerService;
import com.example.billing.service.InvoiceService;
import com.example.billing.service.PaymentService;
import com.example.billing.util.DataAccessException;
import com.example.billing.util.ValidationException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class PaymentPanel extends JPanel {
    private PaymentService paymentService;
    private InvoiceService invoiceService;
    private CustomerService customerService;
    private JTable invoiceTable;
    private DefaultTableModel tableModel;

    public PaymentPanel() {
        this.paymentService = new PaymentService();
        this.invoiceService = new InvoiceService();
        this.customerService = new CustomerService();
        initializeComponents();
        loadInvoices();
    }

    private void initializeComponents() {
        setLayout(new BorderLayout());

        JLabel instructionLabel = new JLabel("Select an invoice from the table below and click 'Record Payment' (or double-click a row)");
        instructionLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(instructionLabel, BorderLayout.NORTH);

        String[] columns = {"ID", "Invoice #", "Customer", "Total", "Paid", "Outstanding", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        invoiceTable = new JTable(tableModel);
        invoiceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        invoiceTable.setRowSelectionAllowed(true);
        invoiceTable.setColumnSelectionAllowed(false);
        invoiceTable.setFillsViewportHeight(true);
        invoiceTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        invoiceTable.setGridColor(Color.LIGHT_GRAY);
        invoiceTable.setShowGrid(true);

        invoiceTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = invoiceTable.rowAtPoint(evt.getPoint());
                    if (row >= 0) {
                        invoiceTable.setRowSelectionInterval(row, row);
                        showRecordPaymentDialog();
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(invoiceTable);
        scrollPane.setPreferredSize(new Dimension(0, 400));

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton recordPaymentButton = new JButton("Record Payment");
        JButton refreshButton = new JButton("Refresh");

        recordPaymentButton.addActionListener(e -> showRecordPaymentDialog());
        refreshButton.addActionListener(e -> loadInvoices());

        buttonPanel.add(recordPaymentButton);
        buttonPanel.add(refreshButton);

        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadInvoices() {
        try {
            List<Invoice> invoices = invoiceService.findAll();
            tableModel.setRowCount(0);
            int rowCount = 0;
            for (Invoice invoice : invoices) {
                try {
                    com.example.billing.model.Customer customer = customerService.findById(invoice.getCustomerId());
                    BigDecimal outstanding = invoice.getOutstandingAmount();
                    tableModel.addRow(new Object[]{
                        invoice.getId(),
                        invoice.getInvoiceNumber(),
                        customer.getName(),
                        invoice.getTotalAmount(),
                        invoice.getAmountPaid(),
                        outstanding,
                        invoice.getStatus()
                    });
                    rowCount++;
                } catch (DataAccessException e) {

                }
            }

            if (rowCount == 0) {
                JOptionPane.showMessageDialog(this, 
                    "No invoices found. Please create an invoice first.",
                    "No Invoices", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (DataAccessException e) {
            JOptionPane.showMessageDialog(this, "Error loading invoices: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showRecordPaymentDialog() {
        int selectedRow = invoiceTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, 
                "Please select an invoice from the table by clicking on a row, then click 'Record Payment'.\n" +
                "You can also double-click a row to record payment.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Object idValue = tableModel.getValueAt(selectedRow, 0);
        Long invoiceId;
        if (idValue instanceof Long) {
            invoiceId = (Long) idValue;
        } else {
            invoiceId = Long.parseLong(idValue.toString());
        }
        try {
            Invoice invoice = invoiceService.findById(invoiceId);
            if (invoice == null) {
                JOptionPane.showMessageDialog(this, "Invoice not found",
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            BigDecimal outstanding = invoice.getOutstandingAmount();
            if (outstanding.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Invoice is already fully paid",
                    "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
            RecordPaymentDialog dialog = new RecordPaymentDialog(parentFrame, invoice, outstanding);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                loadInvoices();
            }
        } catch (DataAccessException e) {
            JOptionPane.showMessageDialog(this, "Error loading invoice: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private class RecordPaymentDialog extends JDialog {
        private Invoice invoice;
        private BigDecimal outstanding;
        private JTextField amountField;
        private JComboBox<String> methodCombo;
        private JTextField referenceField;
        private JTextField dateField;
        private boolean saved = false;

        public RecordPaymentDialog(JFrame parent, Invoice invoice, BigDecimal outstanding) {
            super(parent, "Record Payment", true);
            this.invoice = invoice;
            this.outstanding = outstanding;
            initializeDialog();
        }

        private void initializeDialog() {
            setSize(400, 300);
            setLocationRelativeTo(getParent());

            JPanel panel = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.anchor = GridBagConstraints.WEST;

            gbc.gridx = 0; gbc.gridy = 0;
            gbc.gridwidth = 2;
            panel.add(new JLabel("Invoice: " + invoice.getInvoiceNumber() + 
                " | Outstanding: " + outstanding), gbc);
            gbc.gridwidth = 1;

            gbc.gridx = 0; gbc.gridy = 1;
            panel.add(new JLabel("Payment Date *:"), gbc);
            gbc.gridx = 1;
            dateField = new JTextField(20);
            dateField.setText(LocalDate.now().toString());
            panel.add(dateField, gbc);

            gbc.gridx = 0; gbc.gridy = 2;
            panel.add(new JLabel("Amount *:"), gbc);
            gbc.gridx = 1;
            amountField = new JTextField(20);
            amountField.setText(outstanding.toString());
            panel.add(amountField, gbc);

            gbc.gridx = 0; gbc.gridy = 3;
            panel.add(new JLabel("Payment Method *:"), gbc);
            gbc.gridx = 1;
            methodCombo = new JComboBox<>(new String[]{"CASH", "CARD", "UPI", "BANK_TRANSFER"});
            panel.add(methodCombo, gbc);

            gbc.gridx = 0; gbc.gridy = 4;
            panel.add(new JLabel("Reference Number:"), gbc);
            gbc.gridx = 1;
            referenceField = new JTextField(20);
            panel.add(referenceField, gbc);

            gbc.gridx = 0; gbc.gridy = 5;
            gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.CENTER;
            JPanel buttonPanel = new JPanel(new FlowLayout());
            JButton saveButton = new JButton("Save");
            JButton cancelButton = new JButton("Cancel");

            saveButton.addActionListener(e -> savePayment());
            cancelButton.addActionListener(e -> dispose());

            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);
            panel.add(buttonPanel, gbc);

            add(panel);
        }

        private void savePayment() {
            try {
                LocalDate paymentDate = LocalDate.parse(dateField.getText().trim());
                BigDecimal amount = new BigDecimal(amountField.getText().trim());
                String method = (String) methodCombo.getSelectedItem();
                String reference = referenceField.getText().trim();

                Payment payment = new Payment(invoice.getId(), paymentDate, amount, method,
                    reference.isEmpty() ? null : reference);

                paymentService.addPaymentToInvoice(payment);

                JOptionPane.showMessageDialog(this, "Payment recorded successfully",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                saved = true;
                dispose();

            } catch (java.time.format.DateTimeParseException e) {
                JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD",
                    "Error", JOptionPane.ERROR_MESSAGE);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid amount",
                    "Error", JOptionPane.ERROR_MESSAGE);
            } catch (ValidationException | DataAccessException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        public boolean isSaved() {
            return saved;
        }
    }
}
