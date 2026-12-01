package com.gestioncommerce.dao;

import com.gestioncommerce.database.DBConnection;
import com.gestioncommerce.model.Produit;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProduitDAO {
    private static final String SELECT = "SELECT p.id, p.designation, p.prix_unitaire, p.quantite_stock, p.categorie_id, c.designation AS categorie " +
            "FROM produits p JOIN categories c ON c.id=p.categorie_id ";
    public List<Produit> getAll() throws SQLException {
        List<Produit> result = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(SELECT + "ORDER BY p.id DESC"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) result.add(map(rs));
        }
        return result;
    }
    public List<Produit> getAvailable() throws SQLException {
        List<Produit> result = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(SELECT + "WHERE p.quantite_stock > 0 ORDER BY p.designation"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) result.add(map(rs));
        }
        return result;
    }
    public void insert(Produit p) throws SQLException {
        String sql = "INSERT INTO produits(designation, prix_unitaire, quantite_stock, categorie_id) VALUES(?,?,?,?)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getDesignation()); ps.setBigDecimal(2, p.getPrixUnitaire());
            ps.setInt(3, p.getQuantiteStock()); ps.setInt(4, p.getCategorieId()); ps.executeUpdate();
        }
    }
    public void update(Produit p) throws SQLException {
        String sql = "UPDATE produits SET designation=?, prix_unitaire=?, quantite_stock=?, categorie_id=? WHERE id=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getDesignation()); ps.setBigDecimal(2, p.getPrixUnitaire());
            ps.setInt(3, p.getQuantiteStock()); ps.setInt(4, p.getCategorieId()); ps.setInt(5, p.getId()); ps.executeUpdate();
        }
    }
    public void delete(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM produits WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }
    private Produit map(ResultSet rs) throws SQLException {
        return new Produit(rs.getInt("id"), rs.getString("designation"), rs.getBigDecimal("prix_unitaire"),
                rs.getInt("quantite_stock"), rs.getInt("categorie_id"), rs.getString("categorie"));
    }
}
