package com.pharmacy.dao;

import com.pharmacy.model.Medicine;
import com.pharmacy.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicineDAO {

    public List<Medicine> getAll() throws SQLException {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT * FROM medicines";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Medicine m = new Medicine();
                m.setId(rs.getInt("id"));
                m.setName(rs.getString("name"));
                m.setCompany(rs.getString("company"));
                m.setBatchNo(rs.getString("batch_no"));
                m.setExpiry(rs.getDate("expiry"));
                m.setPrice(rs.getDouble("price"));
                m.setQuantity(rs.getInt("quantity"));
                m.setDescription(rs.getString("description"));
                list.add(m);
            }
        }
        return list;
    }

    public Medicine findById(int id) throws SQLException {
        String sql = "SELECT * FROM medicines WHERE id = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Medicine m = new Medicine();
                    m.setId(rs.getInt("id"));
                    m.setName(rs.getString("name"));
                    m.setCompany(rs.getString("company"));
                    m.setBatchNo(rs.getString("batch_no"));
                    m.setExpiry(rs.getDate("expiry"));
                    m.setPrice(rs.getDouble("price"));
                    m.setQuantity(rs.getInt("quantity"));
                    m.setDescription(rs.getString("description"));
                    return m;
                }
            }
        }
        return null;
    }

    public boolean save(Medicine m) throws SQLException {
        String sql = "INSERT INTO medicines (name, company, batch_no, expiry, price, quantity, description) VALUES (?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getName());
            ps.setString(2, m.getCompany());
            ps.setString(3, m.getBatchNo());
            ps.setDate(4, m.getExpiry());
            ps.setDouble(5, m.getPrice());
            ps.setInt(6, m.getQuantity());
            ps.setString(7, m.getDescription());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Medicine m) throws SQLException {
        String sql = "UPDATE medicines SET name=?, company=?, batch_no=?, expiry=?, price=?, quantity=?, description=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getName());
            ps.setString(2, m.getCompany());
            ps.setString(3, m.getBatchNo());
            ps.setDate(4, m.getExpiry());
            ps.setDouble(5, m.getPrice());
            ps.setInt(6, m.getQuantity());
            ps.setString(7, m.getDescription());
            ps.setInt(8, m.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM medicines WHERE id=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Decrement stock (used when a sale is committed)
    public boolean decrementStock(Connection conn, int medicineId, int qty) throws SQLException {
        String sqlCheck = "SELECT quantity FROM medicines WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sqlCheck)) {
            ps.setInt(1, medicineId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int available = rs.getInt("quantity");
                    if (available < qty) return false;
                } else return false;
            }
        }
        String sqlUpdate = "UPDATE medicines SET quantity = quantity - ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
            ps.setInt(1, qty);
            ps.setInt(2, medicineId);
            return ps.executeUpdate() > 0;
        }
    }
}
