package com.gestioncommerce.dao;

import com.gestioncommerce.database.DBConnection;
import com.gestioncommerce.model.Utilisateur;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAO {

    public Utilisateur authentifier(String login, String password) throws SQLException {
        String sql = "SELECT id, login, role FROM utilisateurs WHERE login=? AND password_hash=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, hash(password));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Utilisateur(
                            rs.getInt("id"),
                            rs.getString("login"),
                            rs.getString("role")
                    );
                }
            }
        }
        return null;
    }

    // Cette méthode est réservée au super-administrateur.
    public List<Utilisateur> getAll(int actorId) throws SQLException {
        List<Utilisateur> result = new ArrayList<>();
        try (Connection c = DBConnection.getConnection()) {
            verifierSuperAdmin(c, actorId);

            String sql = "SELECT id, login, role FROM utilisateurs ORDER BY login";
            try (PreparedStatement ps = c.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new Utilisateur(
                            rs.getInt("id"),
                            rs.getString("login"),
                            rs.getString("role")
                    ));
                }
            }
        }
        return result;
    }

    // Seul un super-administrateur connecté peut créer des comptes ou choisir leur rôle.
    public void insert(String login, String password, String role, int actorId) throws SQLException {
        String normalizedRole = role == null ? "" : role.trim().toUpperCase();
        if (!Utilisateur.ROLE_ADMIN_SUP.equals(normalizedRole)
                && !Utilisateur.ROLE_EMPLOYE.equals(normalizedRole)) {
            throw new SQLException("Niveau d'utilisateur invalide.");
        }
        if (login == null || login.trim().isEmpty()) {
            throw new SQLException("Le login est obligatoire.");
        }
        if (password == null || password.length() < 6) {
            throw new SQLException("Le mot de passe doit contenir au moins 6 caractères.");
        }

        try (Connection c = DBConnection.getConnection()) {
            verifierSuperAdmin(c, actorId);

            String sql = "INSERT INTO utilisateurs(login, password_hash, role) VALUES(?,?,?)";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, login.trim());
                ps.setString(2, hash(password));
                ps.setString(3, normalizedRole);
                ps.executeUpdate();
            }
        }
    }

    /**
     * Supprime un compte. La suppression d'un ADMIN_SUP exige le mot de passe
     * du super-administrateur actuellement connecté. Il est impossible de
     * supprimer son propre compte ou le dernier super-administrateur.
     */
    public void delete(int targetId, int actorId, String adminPassword) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                String actorRole;
                String actorPasswordHash;
                String actorSql = "SELECT role, password_hash FROM utilisateurs WHERE id=?";
                try (PreparedStatement ps = c.prepareStatement(actorSql)) {
                    ps.setInt(1, actorId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Le compte connecté n'existe plus.");
                        }
                        actorRole = rs.getString("role");
                        actorPasswordHash = rs.getString("password_hash");
                    }
                }

                if (!Utilisateur.ROLE_ADMIN_SUP.equalsIgnoreCase(actorRole)) {
                    throw new SQLException("Accès refusé : seul un ADMIN_SUP peut supprimer des utilisateurs.");
                }

                if (targetId == actorId) {
                    throw new SQLException("Vous ne pouvez pas supprimer votre propre compte.");
                }

                String targetRole;
                String targetSql = "SELECT role FROM utilisateurs WHERE id=?";
                try (PreparedStatement ps = c.prepareStatement(targetSql)) {
                    ps.setInt(1, targetId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("L'utilisateur sélectionné n'existe plus.");
                        }
                        targetRole = rs.getString("role");
                    }
                }

                if (Utilisateur.ROLE_ADMIN_SUP.equalsIgnoreCase(targetRole)) {
                    if (adminPassword == null || adminPassword.isEmpty()
                            || !hash(adminPassword).equals(actorPasswordHash)) {
                        throw new SQLException("Mot de passe administrateur incorrect. Suppression annulée.");
                    }

                    String countSql = "SELECT COUNT(*) FROM utilisateurs WHERE role=?";
                    try (PreparedStatement ps = c.prepareStatement(countSql)) {
                        ps.setString(1, Utilisateur.ROLE_ADMIN_SUP);
                        try (ResultSet rs = ps.executeQuery()) {
                            rs.next();
                            if (rs.getInt(1) <= 1) {
                                throw new SQLException("Impossible de supprimer le dernier ADMIN_SUP.");
                            }
                        }
                    }
                }

                try (PreparedStatement ps = c.prepareStatement("DELETE FROM utilisateurs WHERE id=?")) {
                    ps.setInt(1, targetId);
                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("La suppression n'a pas été effectuée.");
                    }
                }

                c.commit();
            } catch (SQLException | RuntimeException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    private void verifierSuperAdmin(Connection c, int actorId) throws SQLException {
        String sql = "SELECT role FROM utilisateurs WHERE id=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, actorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !Utilisateur.ROLE_ADMIN_SUP.equalsIgnoreCase(rs.getString("role"))) {
                    throw new SQLException("Accès refusé : cette opération est réservée à l'ADMIN_SUP.");
                }
            }
        }
    }

    private String hash(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponible", e);
        }
    }
}
