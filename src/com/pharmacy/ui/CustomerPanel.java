package com.pharmacy.ui;

import com.pharmacy.dao.CustomerDAO;
import com.pharmacy.model.Customer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CustomerPanel extends JPanel {
    private JTable table;
    private DefaultTableModel model;

    public CustomerPanel() {
        setLayout(new BorderLayout());
        model = new DefaultTableModel(new String[]{"ID","Name","Phone"},0) { public boolean isCellEditable(int r,int c){return false;} };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Add");
        JButton edit = new JButton("Edit");
        JButton del = new JButton("Delete");
        JButton ref = new JButton("Refresh");
        top.add(add); top.add(edit); top.add(del); top.add(ref);
        add(top, BorderLayout.NORTH);

        ref.addActionListener(e -> loadData());
        add.addActionListener(e -> addCustomer());
        edit.addActionListener(e -> editCustomer());
        del.addActionListener(e -> deleteCustomer());

        loadData();
    }

    private void loadData(){
        try {
            CustomerDAO dao = new CustomerDAO();
            java.util.List<Customer> list = dao.getAll();
            model.setRowCount(0);
            for (Customer c : list) model.addRow(new Object[]{c.getId(), c.getName(), c.getPhone()});
        } catch (Exception ex){ ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage()); }
    }

    private void addCustomer(){
        JTextField name = new JTextField();
        JTextField phone = new JTextField();
        JTextField addr = new JTextField();
        Object[] m = {"Name:", name, "Phone:", phone, "Address:", addr};
        int opt = JOptionPane.showConfirmDialog(this, m, "Add Customer", JOptionPane.OK_CANCEL_OPTION);
        if (opt==JOptionPane.OK_OPTION) {
            try { Customer c = new Customer(); c.setName(name.getText()); c.setPhone(phone.getText()); c.setAddress(addr.getText()); new CustomerDAO().save(c); loadData(); }
            catch (Exception ex){ ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage()); }
        }
    }

    private void editCustomer(){
        int r = table.getSelectedRow(); if (r<0) { JOptionPane.showMessageDialog(this, "Select a customer"); return; }
        int id = (int)model.getValueAt(r,0);
        try {
            CustomerDAO dao = new CustomerDAO();
            java.util.List<Customer> list = dao.getAll();
            Customer found = null; for (Customer c : list) if (c.getId()==id) { found=c; break; }
            if (found==null) return;
            JTextField name = new JTextField(found.getName());
            JTextField phone = new JTextField(found.getPhone());
            JTextField addr = new JTextField(found.getAddress());
            Object[] m = {"Name:", name, "Phone:", phone, "Address:", addr};
            int opt = JOptionPane.showConfirmDialog(this, m, "Edit Customer", JOptionPane.OK_CANCEL_OPTION);
            if (opt==JOptionPane.OK_OPTION) {
                found.setName(name.getText()); found.setPhone(phone.getText()); found.setAddress(addr.getText()); dao.update(found); loadData();
            }
        } catch (Exception ex){ ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage()); }
    }

    private void deleteCustomer(){
        int r = table.getSelectedRow(); if (r<0) { JOptionPane.showMessageDialog(this, "Select a customer"); return; }
        int id = (int)model.getValueAt(r,0);
        int y = JOptionPane.showConfirmDialog(this, "Delete?","Confirm",JOptionPane.YES_NO_OPTION);
        if (y==JOptionPane.YES_OPTION) {
            try { new CustomerDAO().delete(id); loadData(); } catch (Exception ex){ ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage()); }
        }
    }
}
