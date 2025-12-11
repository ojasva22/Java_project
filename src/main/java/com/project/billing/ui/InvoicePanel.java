package com.example.billing.ui;

import com.example.billing.model.Customer;
import com.example.billing.model.Invoice;
import com.example.billing.model.InvoiceItem;
import com.example.billing.model.Product;
import com.example.billing.service.CustomerService;
import com.example.billing.service.InvoiceService;
import com.example.billing.service.ProductService;
import com.example.billing.util.DataAccessException;
import com.example.billing.util.ValidationException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InvoicePanel extends JPanel {
    private InvoiceService invoiceService;
    private CustomerService customerService;
    private ProductService productService;
    private JTable invoiceTable;
    private DefaultTableModel tableModel;

    public InvoicePanel() {
        this.invoiceService = new InvoiceService();
        this.customerService = new CustomerService();
        this.productService = new ProductService();
        initializeComponents();
        loadInvoices();
    }

    private void initializeComponents() {
        setLayout(new BorderLayout());

        String[] columns = {"ID", "Invoice #", "Customer", "Date", "Total", "Paid", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        invoiceTable = new JTable(tableModel);
        invoiceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(invoiceTable);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton createButton = new JButton("Create Invoice");
        JButton viewButton = new JButton("View Invoice");
        JButton refreshButton = new JButton("Refresh");

        createButton.addActionListener(e -> showCreateInvoiceDialog());
        viewButton.addActionListener(e -> viewInvoice());
        refreshButton.addActionListener(e -> loadInvoices());

        buttonPanel.add(createButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(refreshButton);

        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadInvoices() {
        try {
            List<Invoice> invoices = invoiceService.findAll();
            tableModel.setRowCount(0);
            for (Invoice invoice : invoices) {
                try {
                    Customer customer = customerService.findById(invoice.getCustomerId());
                    tableModel.addRow(new Object[]{
                        invoice.getId(),
                        invoice.getInvoiceNumber(),
                        customer.getName(),
                        invoice.getInvoiceDate(),
                        invoice.getTotalAmount(),
                        invoice.getAmountPaid(),
                        invoice.getStatus()
                    });
                } catch (DataAccessException e) {

                }
            }
        } catch (DataAccessException e) {
            JOptionPane.showMessageDialog(this, "Error loading invoices: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showCreateInvoiceDialog() {

        String mobileNumber = JOptionPane.showInputDialog(this,
            "Enter customer mobile number:",
            "Customer Lookup",
            JOptionPane.QUESTION_MESSAGE);

        if (mobileNumber == null || mobileNumber.trim().isEmpty()) {
            return;
        }

        mobileNumber = mobileNumber.trim();
        Customer customer = null;

        try {
            customer = customerService.findByMobileNumber(mobileNumber);

            if (customer == null) {

                int option = JOptionPane.showConfirmDialog(this,
                    "Customer not found. Create new customer?",
                    "Customer Not Found",
                    JOptionPane.YES_NO_OPTION);

                if (option == JOptionPane.YES_OPTION) {
                    customer = showCreateCustomerDialog(mobileNumber);
                    if (customer == null) {
                        return;
                    }
                } else {
                    return;
                }
            } else {

                String message = "Customer found:\n" +
                    "Name: " + customer.getName() + "\n" +
                    "Mobile: " + customer.getMobileNumber() + "\n" +
                    (customer.getEmail() != null ? "Email: " + customer.getEmail() + "\n" : "");
                JOptionPane.showMessageDialog(this, message, "Customer Found",
                    JOptionPane.INFORMATION_MESSAGE);
            }

            JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
            InvoiceCreationDialog dialog = new InvoiceCreationDialog(parentFrame, customer);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                loadInvoices();
            }

        } catch (DataAccessException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Customer showCreateCustomerDialog(String mobileNumber) {
        JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        CreateCustomerDialog dialog = new CreateCustomerDialog(parentFrame, mobileNumber);
        dialog.setVisible(true);
        return dialog.getCustomer();
    }

    private void viewInvoice() {
        int selectedRow = invoiceTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an invoice to view",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Long invoiceId = (Long) tableModel.getValueAt(selectedRow, 0);
        try {
            Invoice invoice = invoiceService.findById(invoiceId);
            List<InvoiceItem> items = invoiceService.getInvoiceItems(invoiceId);
            JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
            ViewInvoiceDialog dialog = new ViewInvoiceDialog(parentFrame, invoice, items);
            dialog.setVisible(true);
        } catch (DataAccessException e) {
            JOptionPane.showMessageDialog(this, "Error loading invoice: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private class CreateCustomerDialog extends JDialog {
        private JTextField nameField;
        private JTextField mobileField;
        private JTextField emailField;
        private JTextField addressField;
        private Customer customer;

        public CreateCustomerDialog(JFrame parent, String mobileNumber) {
            super(parent, "Create New Customer", true);
            initializeDialog(mobileNumber);
        }

        private void initializeDialog(String mobileNumber) {
            setSize(400, 250);
            setLocationRelativeTo(getParent());

            JPanel panel = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.anchor = GridBagConstraints.WEST;

            gbc.gridx = 0; gbc.gridy = 0;
            panel.add(new JLabel("Name *:"), gbc);
            gbc.gridx = 1;
            nameField = new JTextField(20);
            panel.add(nameField, gbc);

            gbc.gridx = 0; gbc.gridy = 1;
            panel.add(new JLabel("Mobile *:"), gbc);
            gbc.gridx = 1;
            mobileField = new JTextField(20);
            mobileField.setText(mobileNumber);
            mobileField.setEditable(false);
            panel.add(mobileField, gbc);

            gbc.gridx = 0; gbc.gridy = 2;
            panel.add(new JLabel("Email:"), gbc);
            gbc.gridx = 1;
            emailField = new JTextField(20);
            panel.add(emailField, gbc);

            gbc.gridx = 0; gbc.gridy = 3;
            panel.add(new JLabel("Address:"), gbc);
            gbc.gridx = 1;
            addressField = new JTextField(20);
            panel.add(addressField, gbc);

            gbc.gridx = 0; gbc.gridy = 4;
            gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.CENTER;
            JPanel buttonPanel = new JPanel(new FlowLayout());
            JButton saveButton = new JButton("Save");
            JButton cancelButton = new JButton("Cancel");

            saveButton.addActionListener(e -> saveCustomer());
            cancelButton.addActionListener(e -> dispose());

            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);
            panel.add(buttonPanel, gbc);

            add(panel);
        }

        private void saveCustomer() {
            try {
                String name = nameField.getText().trim();
                String mobile = mobileField.getText().trim();
                String email = emailField.getText().trim();
                String address = addressField.getText().trim();

                Customer newCustomer = new Customer(name, mobile,
                    email.isEmpty() ? null : email,
                    address.isEmpty() ? null : address);
                Long id = customerService.createCustomer(newCustomer);
                newCustomer.setId(id);
                customer = newCustomer;

                JOptionPane.showMessageDialog(this, "Customer created successfully",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } catch (ValidationException | DataAccessException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        public Customer getCustomer() {
            return customer;
        }
    }

    private class InvoiceCreationDialog extends JDialog {
        private Customer customer;
        private List<InvoiceItem> items;
        private DefaultTableModel itemsTableModel;
        private JTable itemsTable;
        private JComboBox<Product> productCombo;
        private JTextField quantityField;
        private JLabel subtotalLabel;
        private JLabel taxLabel;
        private JTextField discountField;
        private JLabel totalLabel;
        private boolean saved = false;

        public InvoiceCreationDialog(JFrame parent, Customer customer) {
            super(parent, "Create Invoice", true);
            this.customer = customer;
            this.items = new ArrayList<>();
            initializeDialog();
        }

        private void initializeDialog() {
            setSize(800, 600);
            setLocationRelativeTo(getParent());

            JPanel mainPanel = new JPanel(new BorderLayout());

            JPanel customerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            customerPanel.add(new JLabel("Customer: " + customer.getName() + " (" + customer.getMobileNumber() + ")"));
            mainPanel.add(customerPanel, BorderLayout.NORTH);

            String[] columns = {"Product", "Quantity", "Unit Price", "Tax %", "Line Total"};
            itemsTableModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            itemsTable = new JTable(itemsTableModel);
            JScrollPane scrollPane = new JScrollPane(itemsTable);
            mainPanel.add(scrollPane, BorderLayout.CENTER);

            JPanel addItemPanel = new JPanel(new FlowLayout());
            try {
                List<Product> products = productService.findActiveProducts();
                productCombo = new JComboBox<>(products.toArray(new Product[0]));
                productCombo.setRenderer(new DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                                  boolean isSelected, boolean cellHasFocus) {
                        if (value instanceof Product) {
                            value = ((Product) value).getName();
                        }
                        return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    }
                });
            } catch (DataAccessException e) {
                JOptionPane.showMessageDialog(this, "Error loading products: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
                dispose();
                return;
            }

            quantityField = new JTextField(5);
            JButton addItemButton = new JButton("Add Item");
            addItemButton.addActionListener(e -> addItem());
            addItemPanel.add(new JLabel("Product:"));
            addItemPanel.add(productCombo);
            addItemPanel.add(new JLabel("Quantity:"));
            addItemPanel.add(quantityField);
            addItemPanel.add(addItemButton);

            JPanel totalsPanel = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);

            gbc.gridx = 0; gbc.gridy = 0;
            totalsPanel.add(new JLabel("Subtotal:"), gbc);
            gbc.gridx = 1;
            subtotalLabel = new JLabel("0.00");
            totalsPanel.add(subtotalLabel, gbc);

            gbc.gridx = 0; gbc.gridy = 1;
            totalsPanel.add(new JLabel("Tax:"), gbc);
            gbc.gridx = 1;
            taxLabel = new JLabel("0.00");
            totalsPanel.add(taxLabel, gbc);

            gbc.gridx = 0; gbc.gridy = 2;
            totalsPanel.add(new JLabel("Discount:"), gbc);
            gbc.gridx = 1;
            discountField = new JTextField(10);
            discountField.setText("0.00");
            discountField.addActionListener(e -> updateTotals());
            totalsPanel.add(discountField, gbc);

            gbc.gridx = 0; gbc.gridy = 3;
            totalsPanel.add(new JLabel("Total:"), gbc);
            gbc.gridx = 1;
            totalLabel = new JLabel("0.00");
            totalsPanel.add(totalLabel, gbc);

            JPanel buttonPanel = new JPanel(new FlowLayout());
            JButton saveButton = new JButton("Save Invoice");
            JButton cancelButton = new JButton("Cancel");
            saveButton.addActionListener(e -> saveInvoice());
            cancelButton.addActionListener(e -> dispose());
            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);

            JPanel southPanel = new JPanel(new BorderLayout());
            southPanel.add(addItemPanel, BorderLayout.NORTH);
            southPanel.add(totalsPanel, BorderLayout.CENTER);
            southPanel.add(buttonPanel, BorderLayout.SOUTH);

            mainPanel.add(southPanel, BorderLayout.SOUTH);
            add(mainPanel);
        }

        private void addItem() {
            try {
                Product product = (Product) productCombo.getSelectedItem();
                if (product == null) {
                    JOptionPane.showMessageDialog(this, "Please select a product",
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int quantity = Integer.parseInt(quantityField.getText().trim());
                if (quantity <= 0) {
                    JOptionPane.showMessageDialog(this, "Quantity must be greater than 0",
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                InvoiceItem item = new InvoiceItem();
                item.setProductId(product.getId());
                item.setProduct(product);
                item.setQuantity(quantity);
                item.setUnitPrice(product.getUnitPrice());
                item.setTaxRate(product.getTaxRate());
                item.setDiscountAmount(BigDecimal.ZERO);

                BigDecimal lineSubtotal = product.getUnitPrice().multiply(new BigDecimal(quantity));
                item.setLineSubtotal(lineSubtotal);
                BigDecimal lineTax = lineSubtotal.multiply(product.getTaxRate()).divide(new BigDecimal("100"));
                item.setTaxAmount(lineTax);
                BigDecimal lineTotal = lineSubtotal.add(lineTax);
                item.setLineTotal(lineTotal);

                items.add(item);
                itemsTableModel.addRow(new Object[]{
                    product.getName(),
                    quantity,
                    product.getUnitPrice(),
                    product.getTaxRate(),
                    lineTotal
                });

                quantityField.setText("");
                updateTotals();

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid quantity",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        private void updateTotals() {
            BigDecimal subtotal = BigDecimal.ZERO;
            BigDecimal tax = BigDecimal.ZERO;

            for (InvoiceItem item : items) {
                subtotal = subtotal.add(item.getLineSubtotal());
                tax = tax.add(item.getTaxAmount());
            }

            BigDecimal discount = BigDecimal.ZERO;
            try {
                discount = new BigDecimal(discountField.getText().trim());
            } catch (NumberFormatException e) {
                discount = BigDecimal.ZERO;
            }

            BigDecimal total = subtotal.add(tax).subtract(discount);

            subtotalLabel.setText(subtotal.toString());
            taxLabel.setText(tax.toString());
            totalLabel.setText(total.toString());
        }

        private void saveInvoice() {
            if (items.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Invoice must have at least one item",
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                Invoice invoice = new Invoice();
                invoice.setCustomerId(customer.getId());
                invoice.setInvoiceDate(LocalDate.now());
                invoice.setStatus("ISSUED");

                BigDecimal discount = BigDecimal.ZERO;
                try {
                    discount = new BigDecimal(discountField.getText().trim());
                } catch (NumberFormatException e) {
                    discount = BigDecimal.ZERO;
                }
                invoice.setDiscountAmount(discount);

                BigDecimal subtotal = BigDecimal.ZERO;
                BigDecimal tax = BigDecimal.ZERO;
                for (InvoiceItem item : items) {
                    subtotal = subtotal.add(item.getLineSubtotal());
                    tax = tax.add(item.getTaxAmount());
                }
                invoice.setSubtotalAmount(subtotal);
                invoice.setTaxAmount(tax);
                invoice.setTotalAmount(subtotal.add(tax).subtract(discount));
                invoice.setAmountPaid(BigDecimal.ZERO);

                invoiceService.createInvoiceWithItems(invoice, items);

                JOptionPane.showMessageDialog(this, "Invoice created successfully: " + invoice.getInvoiceNumber(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                saved = true;
                dispose();

            } catch (ValidationException | DataAccessException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        public boolean isSaved() {
            return saved;
        }
    }

    private class ViewInvoiceDialog extends JDialog {
        public ViewInvoiceDialog(JFrame parent, Invoice invoice, List<InvoiceItem> items) {
            super(parent, "Invoice: " + invoice.getInvoiceNumber(), true);
            initializeDialog(invoice, items);
        }

        private void initializeDialog(Invoice invoice, List<InvoiceItem> items) {
            setSize(700, 500);
            setLocationRelativeTo(getParent());

            JPanel panel = new JPanel(new BorderLayout());

            JPanel infoPanel = new JPanel(new GridLayout(0, 2, 5, 5));
            infoPanel.add(new JLabel("Invoice Number:"));
            infoPanel.add(new JLabel(invoice.getInvoiceNumber()));
            infoPanel.add(new JLabel("Date:"));
            infoPanel.add(new JLabel(invoice.getInvoiceDate().toString()));
            infoPanel.add(new JLabel("Status:"));
            infoPanel.add(new JLabel(invoice.getStatus()));
            infoPanel.add(new JLabel("Total:"));
            infoPanel.add(new JLabel(invoice.getTotalAmount().toString()));
            infoPanel.add(new JLabel("Paid:"));
            infoPanel.add(new JLabel(invoice.getAmountPaid().toString()));
            infoPanel.add(new JLabel("Outstanding:"));
            infoPanel.add(new JLabel(invoice.getOutstandingAmount().toString()));
            panel.add(infoPanel, BorderLayout.NORTH);

            String[] columns = {"Product", "Quantity", "Unit Price", "Tax %", "Line Total"};
            DefaultTableModel model = new DefaultTableModel(columns, 0);
            for (InvoiceItem item : items) {
                try {
                    Product product = productService.findById(item.getProductId());
                    model.addRow(new Object[]{
                        product.getName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getTaxRate(),
                        item.getLineTotal()
                    });
                } catch (DataAccessException e) {

                }
            }
            JTable table = new JTable(model);
            panel.add(new JScrollPane(table), BorderLayout.CENTER);

            JButton closeButton = new JButton("Close");
            closeButton.addActionListener(e -> dispose());
            JPanel buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.add(closeButton);
            panel.add(buttonPanel, BorderLayout.SOUTH);

            add(panel);
        }
    }
}
