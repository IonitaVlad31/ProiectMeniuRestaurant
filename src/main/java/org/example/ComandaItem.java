package org.example;

import jakarta.persistence.*;

@Entity
public class ComandaItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int cantitate;

    @ManyToOne
    @JoinColumn(name = "produs_id")
    private Produs produs;

    @ManyToOne
    @JoinColumn(name = "comanda_id")
    private Comanda comanda;

    public ComandaItem() {}

    public ComandaItem(Produs produs, int cantitate) {
        this.produs = produs;
        this.cantitate = cantitate;
    }

    public Long getId() { return id; }
    public int getCantitate() { return cantitate; }
    public void setCantitate(int cantitate) { this.cantitate = cantitate; }
    public Produs getProdus() { return produs; }
    public void setProdus(Produs produs) { this.produs = produs; }
    public Comanda getComanda() { return comanda; }
    public void setComanda(Comanda comanda) { this.comanda = comanda; }

    public double getValoareTotala() {
        return produs.getPret() * cantitate;
    }

    @Override
    public String toString() {
        return produs.getNume() + " x " + cantitate;
    }
}
