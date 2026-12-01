package com.gestioncommerce.dao;

import com.gestioncommerce.database.DBConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class VenteDAO {
    /** Enregistre toutes les lignes dans une seule transaction et diminue le stock. */
    public BigDecimal enregistrerVente(int clientId, Map<Integer, Integer> panier) throws SQLException {
        if (panier == null || panier.isEmpty()) throw new SQLException("Le panier est vide.");
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                BigDecimal total = BigDecimal.ZERO;
                String selectSql = "SELECT prix_unitaire, quantite_stock FROM produits WHERE id=? FOR UPDATE";
                try (PreparedStatement select = c.prepareStatement(selectSql)) {
                    for (Map.Entry<Integer, Integer> line : panier.entrySet()) {
                        int productId = line.getKey(); int qty = line.getValue();
                        if (qty <= 0) throw new SQLException("La quantité doit être positive.");
                        select.setInt(1, productId);
                        try (ResultSet rs = select.executeQuery()) {
                            if (!rs.next()) throw new SQLException("Produit introuvable : " + productId);
                            int stock = rs.getInt("quantite_stock");
                            if (stock < qty) throw new SQLException("Stock insuffisant pour le produit ID " + productId + " (stock : " + stock + ").");
                            total = total.add(rs.getBigDecimal("prix_unitaire").multiply(BigDecimal.valueOf(qty)));
                        }
                    }
                }
                int venteId;
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO ventes(client_id,montant_total) VALUES(?,?)", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, clientId); ps.setBigDecimal(2, total); ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("Impossible de récupérer le numéro de vente.");
                        venteId = keys.getInt(1);
                    }
                }
                String lineSql = "INSERT INTO lignes_vente(vente_id,produit_id,quantite,prix_unitaire) " +
                        "SELECT ?, id, ?, prix_unitaire FROM produits WHERE id=?";
                String updateStock = "UPDATE produits SET quantite_stock=quantite_stock-? WHERE id=?";
                try (PreparedStatement linePs = c.prepareStatement(lineSql); PreparedStatement stockPs = c.prepareStatement(updateStock)) {
                    for (Map.Entry<Integer, Integer> line : panier.entrySet()) {
                        linePs.setInt(1, venteId); linePs.setInt(2, line.getValue()); linePs.setInt(3, line.getKey()); linePs.executeUpdate();
                        stockPs.setInt(1, line.getValue()); stockPs.setInt(2, line.getKey()); stockPs.executeUpdate();
                    }
                }
                c.commit();
                return total;
            } catch (SQLException | RuntimeException ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    public List<Object[]> getRecentSales() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT v.id, v.date_vente, c.nom, v.montant_total FROM ventes v JOIN clients c ON c.id=v.client_id ORDER BY v.id DESC LIMIT 12";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) rows.add(new Object[]{rs.getInt(1), rs.getTimestamp(2), rs.getString(3), rs.getBigDecimal(4)});
        }
        return rows;
    }
    public int getSalesCountAll() throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM ventes"); ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
    }
    public BigDecimal getTurnoverAll() throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT COALESCE(SUM(montant_total),0) FROM ventes"); ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getBigDecimal(1); }
    }
    public int getSalesCount(int month, int year) throws SQLException {
        String sql = "SELECT COUNT(*) FROM ventes WHERE MONTH(date_vente)=? AND YEAR(date_vente)=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, month); ps.setInt(2, year); try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }
    public BigDecimal getTurnover(int month, int year) throws SQLException {
        String sql = "SELECT COALESCE(SUM(montant_total),0) FROM ventes WHERE MONTH(date_vente)=? AND YEAR(date_vente)=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, month); ps.setInt(2, year); try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getBigDecimal(1); }
        }
    }
    public List<Object[]> getTopProducts(int month, int year) throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT p.designation, SUM(l.quantite) AS vendu FROM lignes_vente l " +
                "JOIN produits p ON p.id=l.produit_id JOIN ventes v ON v.id=l.vente_id " +
                "WHERE MONTH(v.date_vente)=? AND YEAR(v.date_vente)=? " +
                "GROUP BY p.id,p.designation ORDER BY vendu DESC LIMIT 10";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, month); ps.setInt(2, year); try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) rows.add(new Object[]{rs.getString(1), rs.getInt(2)});
            }
        }
        return rows;
    }
}
