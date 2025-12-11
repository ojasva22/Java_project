package com.example.billing.ui;

import javax.swing.*;
import java.awt.*;

public class MainWindow extends JFrame {
    private JTabbedPane tabbedPane;

    public MainWindow() {
        setTitle("Billing System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        initializeComponents();
    }

    private void initializeComponents() {
        tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Customers", new CustomerPanel());
        tabbedPane.addTab("Products", new ProductPanel());
        tabbedPane.addTab("Invoices", new InvoicePanel());
        tabbedPane.addTab("Payments", new PaymentPanel());
        tabbedPane.addTab("Reports", new ReportPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }
}
