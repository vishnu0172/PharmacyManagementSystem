package com.pharmacy.ui;

import com.pharmacy.dao.MedicineDAO;
import com.pharmacy.model.Medicine;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.util.List;

public class MedicinePanel extends JPanel {
    private JTable table;
    private DefaultTableModel model;

    public MedicinePanel() {
        setLayout(new BorderLayout());
        model = new DefaultTableModel(new String[]{"ID","Name","Price","Qty","Expiry"},0) {
            public boolean isCellEditable(int r,int c){return false;}
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAdd = new JButton("Add");
        JButton btnEdit = new JButton("Edit");
        JButton btnDelete = new JButton("Delete");
        JButton btnRefresh = new JButton("Refresh");
        top.add(btnAdd); top.add(btnEdit); top.add(btnDelete); top.add(btnRefresh);
        add(top, BorderLayout.NORTH);

        btnRefresh.addActionListener(e -> loadData());
        btnAdd.addActionListener(e -> showAddDialog());
        btnEdit.addActionListener(e -> showEditDialog());
        btnDelete.addActionListener(e -> deleteSelected());

        loadData();
    }

    private void loadData(){
        try {
            MedicineDAO dao = new MedicineDAO();
            java.util.List<Medicine> list = dao.getAll();
            model.setRowCount(0);
            for (Medicine m : list) {
                model.addRow(new Object[]{m.getId(), m.getName(), m.getPrice(), m.getQuantity(), m.getExpiry()});
            }
        } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage()); }
    }

    private void showAddDialog(){
        JTextField name = new JTextField();
        JTextField price = new JTextField();
        JTextField qty = new JTextField();
        JTextField expiry = new JTextField(); // yyyy-mm-dd
        Object[] message = {"Name:", name, "Price:", price, "Quantity:", qty, "Expiry (YYYY-MM-DD):", expiry};
        int option = JOptionPane.showConfirmDialog(this, message, "Add Medicine", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                Medicine m = new Medicine();
                m.setName(name.getText());
                m.setPrice(Double.parseDouble(price.getText()));
                m.setQuantity(Integer.parseInt(qty.getText()));
                String exd = expiry.getText().trim();
                if (!exd.isEmpty()) m.setExpiry(Date.valueOf(exd));
                new MedicineDAO().save(m);
                loadData();
            } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage()); }
        }
    }

    private void showEditDialog(){
        int r = table.getSelectedRow();
        if (r<0) { JOptionPane.showMessageDialog(this, "Select a medicine to edit"); return; }
        int id = (int)model.getValueAt(r,0);
        try {
            Medicine m = new MedicineDAO().findById(id);
            if (m==null) return;
            JTextField name = new JTextField(m.getName());
            JTextField price = new JTextField(String.valueOf(m.getPrice()));
            JTextField qty = new JTextField(String.valueOf(m.getQuantity()));
            JTextField expiry = new JTextField(m.getExpiry()!=null?m.getExpiry().toString():"");
            Object[] message = {"Name:", name, "Price:", price, "Quantity:", qty, "Expiry (YYYY-MM-DD):", expiry};
            int option = JOptionPane.showConfirmDialog(this, message, "Edit Medicine", JOptionPane.OK_CANCEL_OPTION);
            if (option==JOptionPane.OK_OPTION) {
                m.setName(name.getText());
                m.setPrice(Double.parseDouble(price.getText()));
                m.setQuantity(Integer.parseInt(qty.getText()));
                String exd = expiry.getText().trim();
                m.setExpiry(exd.isEmpty()?null:Date.valueOf(exd));
                new com.pharmacy.dao.MedicineDAO().update(m);
                loadData();
            }
        } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage()); }
    }

    private void deleteSelected(){
        int r = table.getSelectedRow();
        if (r<0) { JOptionPane.showMessageDialog(this, "Select a medicine to delete"); return; }
        int id = (int)model.getValueAt(r,0);
        int ans = JOptionPane.showConfirmDialog(this, "Delete selected medicine?","Confirm",JOptionPane.YES_NO_OPTION);
        if (ans==JOptionPane.YES_OPTION) {
            try { new MedicineDAO().delete(id); loadData(); } catch (Exception ex){ ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage()); }
        }
    }
}
