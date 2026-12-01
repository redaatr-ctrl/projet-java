package com.gestioncommerce.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Vente {
    private int id;
    private LocalDateTime dateVente;
    private int clientId;
    private BigDecimal montantTotal;

    public Vente() { }
    public Vente(int id, LocalDateTime dateVente, int clientId, BigDecimal montantTotal) {
        this.id = id; this.dateVente = dateVente; this.clientId = clientId; this.montantTotal = montantTotal;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public LocalDateTime getDateVente() { return dateVente; }
    public void setDateVente(LocalDateTime dateVente) { this.dateVente = dateVente; }
    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }
    public BigDecimal getMontantTotal() { return montantTotal; }
    public void setMontantTotal(BigDecimal montantTotal) { this.montantTotal = montantTotal; }
}
