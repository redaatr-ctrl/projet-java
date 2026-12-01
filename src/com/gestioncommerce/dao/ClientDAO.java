package com.gestioncommerce.dao;

import com.gestioncommerce.database.DBConnection;
import com.gestioncommerce.model.Client;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {
    public List<Client> getAll() throws SQLException {
        List<Client> result = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM clients ORDER BY id DESC"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) result.add(new Client(rs.getInt("id"), rs.getString("nom"), rs.getString("telephone"), rs.getString("email")));
        }
        return result;
    }
    public void insert(Client x) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("INSERT INTO clients(nom,telephone,email) VALUES(?,?,?)")) {
            ps.setString(1, x.getNom()); ps.setString(2, x.getTelephone()); ps.setString(3, x.getEmail()); ps.executeUpdate();
        }
    }
    public void update(Client x) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE clients SET nom=?,telephone=?,email=? WHERE id=?")) {
            ps.setString(1, x.getNom()); ps.setString(2, x.getTelephone()); ps.setString(3, x.getEmail()); ps.setInt(4, x.getId()); ps.executeUpdate();
        }
    }
    public void delete(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM clients WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }
}
