package com.gestioncommerce.model;

import java.math.BigDecimal;

public class Produit {
    private int id;
    private String designation;
    private BigDecimal prixUnitaire;
    private int quantiteStock;
    private int categorieId;
    private String categorieDesignation;

    public Produit() { }
    public Produit(int id, String designation, BigDecimal prixUnitaire, int quantiteStock,
                   int categorieId, String categorieDesignation) {
        this.id = id; this.designation = designation; this.prixUnitaire = prixUnitaire;
        this.quantiteStock = quantiteStock; this.categorieId = categorieId;
        this.categorieDesignation = categorieDesignation;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public BigDecimal getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(BigDecimal prixUnitaire) { this.prixUnitaire = prixUnitaire; }
    public int getQuantiteStock() { return quantiteStock; }
    public void setQuantiteStock(int quantiteStock) { this.quantiteStock = quantiteStock; }
    public int getCategorieId() { return categorieId; }
    public void setCategorieId(int categorieId) { this.categorieId = categorieId; }
    public String getCategorieDesignation() { return categorieDesignation; }
    public void setCategorieDesignation(String categorieDesignation) { this.categorieDesignation = categorieDesignation; }
    @Override public String toString() { return designation + " (stock : " + quantiteStock + ")"; }
}
