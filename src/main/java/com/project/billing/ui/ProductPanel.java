package com.example.billing.ui;

import com.example.billing.model.Product;
import com.example.billing.service.ProductService;
import com.example.billing.util.DataAccessException;
import com.example.billing.util.ValidationException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class ProductPanel extends JPanel {
    private ProductService productService;
    private JTable productTable;
    private DefaultTableModel tableModel;

    public ProductPanel() {
        this.productService = new ProductService();
        initializeComponents();
        loadProducts();
    }

    private void initializeComponents() {
        setLayout(new BorderLayout());

        String[] columns = {"ID", "Name", "Description", "Unit Price", "Tax Rate %", "Active"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        productTable = new JTable(tableModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(productTable);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("Add Product");
        JButton editButton = new JButton("Edit Product");
        JButton deactivateButton = new JButton("Deactivate");
        JButton refreshButton = new JButton("Refresh");

        addButton.addActionListener(e -> showAddProductDialog());
        editButton.addActionListener(e -> showEditProductDialog());
        deactivateButton.addActionListener(e -> deactivateProduct());
        refreshButton.addActionListener(e -> loadProducts());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deactivateButton);
        buttonPanel.add(refreshButton);

        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadProducts() {
        try {
            List<Product> products = productService.findAll();
            tableModel.setRowCount(0);
            for (Product product : products) {
                tableModel.addRow(new Object[]{
                    product.getId(),
                    product.getName(),
                    product.getDescription() != null ? product.getDescription() : "",
                    product.getUnitPrice(),
                    product.getTaxRate(),
                    product.getIsActive() ? "Yes" : "No"
                });
            }
        } catch (DataAccessException e) {
            JOptionPane.showMessageDialog(this, "Error loading products: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAddProductDialog() {
        JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        ProductDialog dialog = new ProductDialog(parentFrame, null);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadProducts();
        }
    }

    private void showEditProductDialog() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a product to edit",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Long productId = (Long) tableModel.getValueAt(selectedRow, 0);
        try {
            Product product = productService.findById(productId);
            JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
            ProductDialog dialog = new ProductDialog(parentFrame, product);
            dialog.setVisible(true);
            if (dialog.isSaved()) {
                loadProducts();
            }
        } catch (DataAccessException e) {
            JOptionPane.showMessageDialog(this, "Error loading product: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deactivateProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a product to deactivate",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Long productId = (Long) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to deactivate this product?",
            "Confirm Deactivation", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                productService.deactivateProduct(productId);
                JOptionPane.showMessageDialog(this, "Product deactivated successfully",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                loadProducts();
            } catch (DataAccessException e) {
                JOptionPane.showMessageDialog(this, "Error deactivating product: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class ProductDialog extends JDialog {
        private JTextField nameField;
        private JTextArea descriptionArea;
        private JTextField unitPriceField;
        private JTextField taxRateField;
        private JCheckBox activeCheckBox;
        private boolean saved = false;
        private Product product;

        public ProductDialog(JFrame parent, Product product) {
            super(parent, product == null ? "Add Product" : "Edit Product", true);
            this.product = product;
            initializeDialog();
        }

        private void initializeDialog() {
            setSize(450, 350);
            setLocationRelativeTo(getParent());

            JPanel panel = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.anchor = GridBagConstraints.WEST;

            gbc.gridx = 0; gbc.gridy = 0;
            panel.add(new JLabel("Name *:"), gbc);
            gbc.gridx = 1;
            nameField = new JTextField(25);
            panel.add(nameField, gbc);

            gbc.gridx = 0; gbc.gridy = 1;
            panel.add(new JLabel("Description:"), gbc);
            gbc.gridx = 1;
            descriptionArea = new JTextArea(3, 25);
            descriptionArea.setLineWrap(true);
            panel.add(new JScrollPane(descriptionArea), gbc);

            gbc.gridx = 0; gbc.gridy = 2;
            panel.add(new JLabel("Unit Price *:"), gbc);
            gbc.gridx = 1;
            unitPriceField = new JTextField(25);
            panel.add(unitPriceField, gbc);

            gbc.gridx = 0; gbc.gridy = 3;
            panel.add(new JLabel("Tax Rate % *:"), gbc);
            gbc.gridx = 1;
            taxRateField = new JTextField(25);
            panel.add(taxRateField, gbc);

            gbc.gridx = 0; gbc.gridy = 4;
            panel.add(new JLabel("Active:"), gbc);
            gbc.gridx = 1;
            activeCheckBox = new JCheckBox();
            activeCheckBox.setSelected(true);
            panel.add(activeCheckBox, gbc);

            gbc.gridx = 0; gbc.gridy = 5;
            gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.CENTER;
            JPanel buttonPanel = new JPanel(new FlowLayout());
            JButton saveButton = new JButton("Save");
            JButton cancelButton = new JButton("Cancel");

            saveButton.addActionListener(e -> saveProduct());
            cancelButton.addActionListener(e -> dispose());

            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);
            panel.add(buttonPanel, gbc);

            if (product != null) {
                nameField.setText(product.getName());
                descriptionArea.setText(product.getDescription() != null ? product.getDescription() : "");
                unitPriceField.setText(product.getUnitPrice().toString());
                taxRateField.setText(product.getTaxRate().toString());
                activeCheckBox.setSelected(product.getIsActive());
            }

            add(panel);
        }

        private void saveProduct() {
            try {
                String name = nameField.getText().trim();
                String description = descriptionArea.getText().trim();
                BigDecimal unitPrice = new BigDecimal(unitPriceField.getText().trim());
                BigDecimal taxRate = new BigDecimal(taxRateField.getText().trim());
                boolean isActive = activeCheckBox.isSelected();

                if (product == null) {

                    Product newProduct = new Product(name,
                        description.isEmpty() ? null : description,
                        unitPrice, taxRate, isActive);
                    productService.createProduct(newProduct);
                    JOptionPane.showMessageDialog(this, "Product created successfully",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {

                    product.setName(name);
                    product.setDescription(description.isEmpty() ? null : description);
                    product.setUnitPrice(unitPrice);
                    product.setTaxRate(taxRate);
                    product.setIsActive(isActive);
                    productService.updateProduct(product);
                    JOptionPane.showMessageDialog(this, "Product updated successfully",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                }
                saved = true;
                dispose();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid number format",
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
