package org.example;

import org.example.strategii.StrategieReducere;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

@Entity
public class Comanda {
    public static final double TVA = 0.09;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numar_masa")
    private int numarMasa;

    @Column(name = "data_ora")
    private LocalDateTime dataOra;

    @Column(name = "total")
    private double total;

    @OneToMany(mappedBy = "comanda", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ComandaItem> items = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Transient
    private StrategieReducere strategie;

    public Comanda() {
        this.dataOra = LocalDateTime.now();
    }

    public void adaugaProdus(Produs produs, int cantitate) {
        for(ComandaItem item : items) {
            if(item.getProdus().getId().equals(produs.getId())) {
                item.setCantitate(item.getCantitate() + cantitate);
                return;
            }
        }

        ComandaItem itemNou = new ComandaItem(produs, cantitate);
        itemNou.setComanda(this);
        items.add(itemNou);
    }

    public void scadeProdus(Produs produs) {
        ComandaItem itemDeSters = null;

        for (ComandaItem item : items) {
            if (item.getProdus().getId().equals(produs.getId())) {
                if (item.getCantitate() > 1) {
                    item.setCantitate(item.getCantitate() - 1);
                } else {
                    itemDeSters = item;
                }
                break;
            }
        }

        if (itemDeSters != null) {
            items.remove(itemDeSters);
            itemDeSters.setComanda(null);
        }
    }

    public double calculareTotalBrut() {
        double totalBrut = 0;
        for (ComandaItem item : items) {
            totalBrut += item.getProdus().getPret() * item.getCantitate();
        }
        return totalBrut;
    }

    public List<ComandaItem> getItems() {
        return items;
    }

    public StrategieReducere getStrategie() { return strategie; }
    public void setStrategie(StrategieReducere strategie) {
        this.strategie = strategie;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public int getNumarMasa() { return numarMasa; }
    public void setNumarMasa(int numarMasa) { this.numarMasa = numarMasa; }
    public LocalDateTime getDataOra() { return dataOra; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public void afisareComanda() {
        System.out.println("Detalii comanda #" + (id != null ? id : "Noua"));
        double totalBrut = calculareTotalBrut();

        for(ComandaItem item : items) {
            System.out.printf("%dx %s (%.2f RON) - %.2f RON\n",
                    item.getCantitate(),
                    item.getProdus().getNume(),
                    item.getProdus().getPret(),
                    item.getValoareTotala());
        }
        System.out.println("-".repeat(30));

        double valoareReducere = 0;
        if (strategie != null) {
            valoareReducere = strategie.calculareReducere(this);
            System.out.printf("Reducere (%s): -%.2f RON\n", strategie.getNumeReducere(), valoareReducere);
        }

        final double totalInainteDeTVA = totalBrut - valoareReducere;
        final double valoareTVA = totalBrut * TVA;
        final double totalNet = totalInainteDeTVA + valoareTVA;

        System.out.printf("Total brut: %.2f RON\n", totalInainteDeTVA);
        System.out.printf("TVA (%.0f%%): +%.2f RON\n", TVA * 100, valoareTVA);
        System.out.println("=".repeat(30));
        System.out.printf("Total de plata: %.2f RON\n", totalNet);
        System.out.println("-".repeat(30));
    }
}