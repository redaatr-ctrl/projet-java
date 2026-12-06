package com.gestioncommerce.model;

public class Utilisateur {
    public static final String ROLE_ADMIN_SUP = "ADMIN_SUP";
    public static final String ROLE_EMPLOYE = "EMPLOYE";

    private int id;
    private String login;
    private String role;

    public Utilisateur() {
    }

    public Utilisateur(int id, String login, String role) {
        this.id = id;
        this.login = login;
        this.role = role;
    }

    // Conservé pour rester compatible avec un éventuel ancien appel.
    public Utilisateur(int id, String login) {
        this(id, login, ROLE_EMPLOYE);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isSuperAdmin() {
        return ROLE_ADMIN_SUP.equalsIgnoreCase(role);
    }

    @Override
    public String toString() {
        return login;
    }
}
