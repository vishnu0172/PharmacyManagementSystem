package com.pharmacy.ui;

import com.pharmacy.dao.MedicineDAO;
import com.pharmacy.dao.SaleDAO;
import com.pharmacy.dao.SaleDAO.CartLine;
import com.pharmacy.model.Medicine;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BillingPanel extends JPanel {
    private JTable table;
    private DefaultTableModel model;
    private List<CartLine> cart = new ArrayList<>();

    public BillingPanel() {
        setLayout(new BorderLayout());
        model = new DefaultTableModel(new String[]{"Medicine","UnitPrice","Qty","Amount"},0) { public boolean isCellEditable(int r,int c){return false;} };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Add Medicine");
        JButton remove = new JButton("Remove");
        JButton total = new JButton("Total & Checkout");
        top.add(add); top.add(remove); top.add(total);
        add(top, BorderLayout.NORTH);

        add.addActionListener(e -> addMedicineToCart());
        remove.addActionListener(e -> removeSelected());
        total.addActionListener(e -> checkout());
    }

    private void addMedicineToCart(){
        String idStr = JOptionPane.showInputDialog(this, "Enter medicine ID:");
        if (idStr==null) return;
        try {
            int id = Integer.parseInt(idStr.trim());
            Medicine m = new MedicineDAO().findById(id);
            if (m==null) { JOptionPane.showMessageDialog(this, "Medicine not found"); return; }
            String qtyStr = JOptionPane.showInputDialog(this, "Enter quantity:"); if (qtyStr==null) return;
            int q = Integer.parseInt(qtyStr.trim());
            if (q>m.getQuantity()) { JOptionPane.showMessageDialog(this, "Not enough stock"); return; }
            CartLine ln = new CartLine(m.getId(), q, m.getPrice());
            cart.add(ln);
            model.addRow(new Object[]{m.getName(), m.getPrice(), q, ln.qty * ln.unitPrice});
        } catch (Exception ex){ ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage()); }
    }

    private void removeSelected(){
        int r = table.getSelectedRow(); if (r<0) return; cart.remove(r); model.removeRow(r);
    }

    private void checkout(){
        double sum=0; for (CartLine l:cart) sum+=l.qty * l.unitPrice;
        String custIdStr = JOptionPane.showInputDialog(this, "Enter customer ID (or leave blank):");
        Integer cid = null;
        if (custIdStr!=null && !custIdStr.trim().isEmpty()) cid = Integer.parseInt(custIdStr.trim());
        int confirm = JOptionPane.showConfirmDialog(this, "Total: " + sum + "\nCommit sale?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                SaleDAO saleDAO = new SaleDAO();
                if (saleDAO.commitSale(cid, cart, sum)) {
                    JOptionPane.showMessageDialog(this, "Sale committed!");
                    cart.clear();
                    model.setRowCount(0);
                } else {
                    JOptionPane.showMessageDialog(this, "Sale failed.");
                }
            } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        }
    }
}
