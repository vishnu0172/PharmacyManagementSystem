package com.pharmacy.ui;

import com.pharmacy.model.User;

import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {
    private User user;

    public DashboardFrame(User user) {
        this.user = user;
        setTitle("Pharmacy Management - Dashboard");
        setSize(900,600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        init();
    }

    private void init() {
        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("Menu");
        JMenuItem logout = new JMenuItem("Logout");
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        menu.add(logout);
        menuBar.add(menu);
        setJMenuBar(menuBar);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Medicines", new MedicinePanel());
        tabs.addTab("Customers", new CustomerPanel());
        tabs.addTab("Billing", new BillingPanel());

        add(tabs, BorderLayout.CENTER);

        JLabel lbl = new JLabel("Welcome, "+ (user.getFullname()!=null?user.getFullname():user.getUsername()));
        add(lbl, BorderLayout.SOUTH);
    }
}
