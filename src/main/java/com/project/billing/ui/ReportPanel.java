package com.example.billing.ui;

import com.example.billing.model.Customer;
import com.example.billing.service.CustomerService;
import com.example.billing.service.ReportService;
import com.example.billing.util.DataAccessException;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ReportPanel extends JPanel {
    private ReportService reportService;
    private CustomerService customerService;
    private JLabel todayInvoiceCountLabel;
    private JLabel todayTotalBilledLabel;
    private JLabel todayTotalTaxLabel;
    private JComboBox<Customer> customerCombo;
    private JLabel customerTotalBilledLabel;
    private JLabel customerTotalPaidLabel;
    private JLabel customerPendingLabel;

    public ReportPanel() {
        this.reportService = new ReportService();
        this.customerService = new CustomerService();
        initializeComponents();
        loadTodaySummary();
    }

    private void initializeComponents() {
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(new JLabel("Today's Summary"), gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 1;
        mainPanel.add(new JLabel("Number of Invoices:"), gbc);
        gbc.gridx = 1;
        todayInvoiceCountLabel = new JLabel("0");
        mainPanel.add(todayInvoiceCountLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        mainPanel.add(new JLabel("Total Billed:"), gbc);
        gbc.gridx = 1;
        todayTotalBilledLabel = new JLabel("0.00");
        mainPanel.add(todayTotalBilledLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        mainPanel.add(new JLabel("Total Tax:"), gbc);
        gbc.gridx = 1;
        todayTotalTaxLabel = new JLabel("0.00");
        mainPanel.add(todayTotalTaxLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        mainPanel.add(new JLabel("Customer Summary"), gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 5;
        mainPanel.add(new JLabel("Select Customer:"), gbc);
        gbc.gridx = 1;
        try {
            List<Customer> customers = customerService.findAll();
            customerCombo = new JComboBox<>();

            customerCombo.addItem(null);

            for (Customer customer : customers) {
                customerCombo.addItem(customer);
            }

            customerCombo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                              boolean isSelected, boolean cellHasFocus) {
                    if (value == null) {
                        value = "-- Select Customer --";
                    } else if (value instanceof Customer) {
                        value = ((Customer) value).getName() + " (" + ((Customer) value).getMobileNumber() + ")";
                    }
                    return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                }
            });

            customerCombo.addActionListener(e -> {
                if (customerCombo.getSelectedItem() != null) {
                    loadCustomerSummary();
                } else {

                    if (customerTotalBilledLabel != null) {
                        customerTotalBilledLabel.setText("0.00");
                        customerTotalPaidLabel.setText("0.00");
                        customerPendingLabel.setText("0.00");
                    }
                }
            });
        } catch (DataAccessException e) {
            customerCombo = new JComboBox<>();
            customerCombo.addItem(null);
            JOptionPane.showMessageDialog(this, "Error loading customers: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
        mainPanel.add(customerCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        mainPanel.add(new JLabel("Total Billed:"), gbc);
        gbc.gridx = 1;
        customerTotalBilledLabel = new JLabel("0.00");
        mainPanel.add(customerTotalBilledLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 7;
        mainPanel.add(new JLabel("Total Paid:"), gbc);
        gbc.gridx = 1;
        customerTotalPaidLabel = new JLabel("0.00");
        mainPanel.add(customerTotalPaidLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 8;
        mainPanel.add(new JLabel("Pending:"), gbc);
        gbc.gridx = 1;
        customerPendingLabel = new JLabel("0.00");
        mainPanel.add(customerPendingLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 9;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> {
            loadTodaySummary();
            refreshCustomerList();
            loadCustomerSummary();
        });
        mainPanel.add(refreshButton, gbc);

        add(mainPanel, BorderLayout.CENTER);

        SwingUtilities.invokeLater(() -> {
            if (customerCombo != null && customerCombo.getItemCount() > 1) {
                customerCombo.setSelectedIndex(1);
                loadCustomerSummary();
            }
        });
    }

    private void loadTodaySummary() {
        try {
            ReportService.TodaySummary summary = reportService.getTodaySummary();
            todayInvoiceCountLabel.setText(String.valueOf(summary.getInvoiceCount()));
            todayTotalBilledLabel.setText(summary.getTotalBilled().toString());
            todayTotalTaxLabel.setText(summary.getTotalTax().toString());
        } catch (DataAccessException e) {
            JOptionPane.showMessageDialog(this, "Error loading today's summary: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshCustomerList() {
        try {
            List<Customer> customers = customerService.findAll();
            Customer currentSelection = (Customer) customerCombo.getSelectedItem();

            customerCombo.removeAllItems();
            customerCombo.addItem(null);

            for (Customer customer : customers) {
                customerCombo.addItem(customer);
            }

            if (currentSelection != null) {
                for (int i = 0; i < customerCombo.getItemCount(); i++) {
                    Customer item = (Customer) customerCombo.getItemAt(i);
                    if (item != null && item.getId().equals(currentSelection.getId())) {
                        customerCombo.setSelectedIndex(i);
                        break;
                    }
                }
            }
        } catch (DataAccessException e) {
            JOptionPane.showMessageDialog(this, "Error refreshing customer list: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadCustomerSummary() {

        if (customerTotalBilledLabel == null || customerTotalPaidLabel == null || customerPendingLabel == null) {
            return;
        }

        Customer selectedCustomer = (Customer) customerCombo.getSelectedItem();
        if (selectedCustomer == null) {
            customerTotalBilledLabel.setText("0.00");
            customerTotalPaidLabel.setText("0.00");
            customerPendingLabel.setText("0.00");
            return;
        }

        try {
            ReportService.CustomerSummary summary = reportService.getCustomerSummary(selectedCustomer.getId());
            customerTotalBilledLabel.setText(summary.getTotalBilled().toString());
            customerTotalPaidLabel.setText(summary.getTotalPaid().toString());
            customerPendingLabel.setText(summary.getPending().toString());
        } catch (DataAccessException e) {
            JOptionPane.showMessageDialog(this, "Error loading customer summary: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
