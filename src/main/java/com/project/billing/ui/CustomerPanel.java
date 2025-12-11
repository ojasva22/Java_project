package com.example.billing.ui;

import com.example.billing.model.Customer;
import com.example.billing.service.CustomerService;
import com.example.billing.util.DataAccessException;
import com.example.billing.util.ValidationException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CustomerPanel extends JPanel {
    private CustomerService customerService;
    private JTable customerTable;
    private DefaultTableModel tableModel;

    public CustomerPanel() {
        this.customerService = new CustomerService();
        initializeComponents();
        loadCustomers();
    }

    private void initializeComponents() {
        setLayout(new BorderLayout());

        String[] columns = {"ID", "Name", "Mobile", "Email", "Address"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        customerTable = new JTable(tableModel);
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(customerTable);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("Add Customer");
        JButton editButton = new JButton("Edit Customer");
        JButton refreshButton = new JButton("Refresh");

        addButton.addActionListener(e -> showAddCustomerDialog());
        editButton.addActionListener(e -> showEditCustomerDialog());
        refreshButton.addActionListener(e -> loadCustomers());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(refreshButton);

        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadCustomers() {
        try {
            List<Customer> customers = customerService.findAll();
            tableModel.setRowCount(0);
            for (Customer customer : customers) {
                tableModel.addRow(new Object[]{
                    customer.getId(),
                    customer.getName(),
                    customer.getMobileNumber(),
                    customer.getEmail() != null ? customer.getEmail() : "",
                    customer.getAddress() != null ? customer.getAddress() : ""
                });
            }
        } catch (DataAccessException e) {
            JOptionPane.showMessageDialog(this, "Error loading customers: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAddCustomerDialog() {
        JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        CustomerDialog dialog = new CustomerDialog(parentFrame, null);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadCustomers();
        }
    }

    private void showEditCustomerDialog() {
        int selectedRow = customerTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a customer to edit",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Long customerId = (Long) tableModel.getValueAt(selectedRow, 0);
        try {
            Customer customer = customerService.findById(customerId);
            JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
            CustomerDialog dialog = new CustomerDialog(parentFrame, customer);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                loadCustomers();
            }
        } catch (DataAccessException e) {
            JOptionPane.showMessageDialog(this, "Error loading customer: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private class CustomerDialog extends JDialog {
        private JTextField nameField;
        private JTextField mobileField;
        private JTextField emailField;
        private JTextField addressField;
        private boolean saved = false;
        private Customer customer;

        public CustomerDialog(JFrame parent, Customer customer) {
            super(parent, customer == null ? "Add Customer" : "Edit Customer", true);
            this.customer = customer;
            initializeDialog();
        }

        private void initializeDialog() {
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
            if (customer != null) {
                mobileField.setEditable(false);
            }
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

            if (customer != null) {
                nameField.setText(customer.getName());
                mobileField.setText(customer.getMobileNumber());
                emailField.setText(customer.getEmail() != null ? customer.getEmail() : "");
                addressField.setText(customer.getAddress() != null ? customer.getAddress() : "");
            }

            add(panel);
        }

        private void saveCustomer() {
            try {
                String name = nameField.getText().trim();
                String mobile = mobileField.getText().trim();
                String email = emailField.getText().trim();
                String address = addressField.getText().trim();

                if (customer == null) {

                    Customer newCustomer = new Customer(name, mobile, 
                        email.isEmpty() ? null : email, 
                        address.isEmpty() ? null : address);
                    customerService.createCustomer(newCustomer);
                    JOptionPane.showMessageDialog(this, "Customer created successfully",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {

                    customer.setName(name);
                    customer.setEmail(email.isEmpty() ? null : email);
                    customer.setAddress(address.isEmpty() ? null : address);
                    customerService.updateCustomer(customer);
                    JOptionPane.showMessageDialog(this, "Customer updated successfully",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                }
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
}
