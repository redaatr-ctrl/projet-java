package com.gestioncommerce.model;

import java.math.BigDecimal;

public class LigneVente {
    private int id;
    private int venteId;
    private int produitId;
    private int quantite;
    private BigDecimal prixUnitaire;

    public LigneVente() { }
    public LigneVente(int id, int venteId, int produitId, int quantite, BigDecimal prixUnitaire) {
        this.id = id; this.venteId = venteId; this.produitId = produitId;
        this.quantite = quantite; this.prixUnitaire = prixUnitaire;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getVenteId() { return venteId; }
    public void setVenteId(int venteId) { this.venteId = venteId; }
    public int getProduitId() { return produitId; }
    public void setProduitId(int produitId) { this.produitId = produitId; }
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
    public BigDecimal getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(BigDecimal prixUnitaire) { this.prixUnitaire = prixUnitaire; }
}
