package com.gestioncommerce.model;

public class Utilisateur {
    private int id;
    private String login;

    public Utilisateur() { }
    public Utilisateur(int id, String login) { this.id = id; this.login = login; }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    @Override public String toString() { return login; }
}
