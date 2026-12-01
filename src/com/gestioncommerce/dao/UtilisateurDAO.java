package com.gestioncommerce.dao;

import com.gestioncommerce.database.DBConnection;
import com.gestioncommerce.model.Utilisateur;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAO {
    public Utilisateur authentifier(String login, String password) throws SQLException {
        String sql = "SELECT id, login FROM utilisateurs WHERE login=? AND password_hash=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, login); ps.setString(2, hash(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return new Utilisateur(rs.getInt("id"), rs.getString("login"));
            }
        }
        return null;
    }
    public List<Utilisateur> getAll() throws SQLException {
        List<Utilisateur> result = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT id,login FROM utilisateurs ORDER BY login"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) result.add(new Utilisateur(rs.getInt("id"), rs.getString("login")));
        }
        return result;
    }
    public void insert(String login, String password) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("INSERT INTO utilisateurs(login,password_hash) VALUES(?,?)")) {
            ps.setString(1, login); ps.setString(2, hash(password)); ps.executeUpdate();
        }
    }
    public void delete(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM utilisateurs WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }
    private String hash(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponible", e);
        }
    }
}
