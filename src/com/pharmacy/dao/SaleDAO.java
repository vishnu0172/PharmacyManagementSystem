package com.pharmacy.dao;

import com.pharmacy.model.Medicine;
import com.pharmacy.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class SaleDAO {

    private MedicineDAO medicineDAO = new MedicineDAO();

    // cart: list of (medicineId, qty, unitPrice)
    public boolean commitSale(Integer customerId, List<CartLine> cart, double total) throws SQLException {
        String insertSale = "INSERT INTO sales (customer_id, total) VALUES (?,?)";
        String insertItem = "INSERT INTO sale_items (sale_id, medicine_id, quantity, unit_price) VALUES (?,?,?,?)";

        try (Connection conn = DBConnection.getConnection()) {
            try {
                conn.setAutoCommit(false);
                try (PreparedStatement psSale = conn.prepareStatement(insertSale, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    if (customerId == null) psSale.setNull(1, java.sql.Types.INTEGER);
                    else psSale.setInt(1, customerId);
                    psSale.setDouble(2, total);
                    psSale.executeUpdate();
                    try (ResultSet rs = psSale.getGeneratedKeys()) {
                        if (rs.next()) {
                            int saleId = rs.getInt(1);
                            try (PreparedStatement psItem = conn.prepareStatement(insertItem)) {
                                for (CartLine line : cart) {
                                    // decrement stock (locks row)
                                    boolean ok = medicineDAO.decrementStock(conn, line.medicineId, line.qty);
                                    if (!ok) throw new SQLException("Insufficient stock for medicine id " + line.medicineId);
                                    psItem.setInt(1, saleId);
                                    psItem.setInt(2, line.medicineId);
                                    psItem.setInt(3, line.qty);
                                    psItem.setDouble(4, line.unitPrice);
                                    psItem.addBatch();
                                }
                                psItem.executeBatch();
                            }
                        } else throw new SQLException("Failed to create sale");
                    }
                }
                conn.commit();
                return true;
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public static class CartLine {
        public int medicineId;
        public int qty;
        public double unitPrice;
        public CartLine(int medicineId, int qty, double unitPrice) {
            this.medicineId = medicineId; this.qty = qty; this.unitPrice = unitPrice;
        }
    }
}
