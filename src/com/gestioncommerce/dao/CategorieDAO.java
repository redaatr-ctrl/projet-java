package com.gestioncommerce.dao;

import com.gestioncommerce.database.DBConnection;
import com.gestioncommerce.model.Categorie;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategorieDAO {
    public List<Categorie> getAll() throws SQLException {
        List<Categorie> result = new ArrayList<>();
        String sql = "SELECT id, designation, description FROM categories ORDER BY designation";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) result.add(new Categorie(rs.getInt("id"), rs.getString("designation"), rs.getString("description")));
        }
        return result;
    }
    public void insert(Categorie x) throws SQLException {
        String sql = "INSERT INTO categories(designation, description) VALUES(?, ?)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, x.getDesignation()); ps.setString(2, x.getDescription()); ps.executeUpdate();
        }
    }
    public void update(Categorie x) throws SQLException {
        String sql = "UPDATE categories SET designation=?, description=? WHERE id=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, x.getDesignation()); ps.setString(2, x.getDescription()); ps.setInt(3, x.getId()); ps.executeUpdate();
        }
    }
    public void delete(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM categories WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }
}
