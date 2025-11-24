package org.example;

import org.example.strategii.StrategieReducere;

import java.util.HashMap;
import java.util.Map;

public class Comanda {
    public static final double TVA = 0.09;

    private Map<Produs, Integer> articole = new HashMap<>();
    private StrategieReducere strategie;

    public Map<Produs, Integer> getArticole() {
        return articole;
    }

    public void setStrategie(StrategieReducere strategie) {
        this.strategie = strategie;
    }

    public void adaugaProdus(Produs produs, int cantitate) {
        articole.merge(produs, cantitate, Integer::sum);
    }

    public double calculareTotalBrut() {
        double totalBrut = 0;
        for (Map.Entry<Produs, Integer> entry : articole.entrySet()) {
            final Produs produs = entry.getKey();
            final int cantitate = entry.getValue();
            totalBrut += produs.getPret() * cantitate;
        }
        return totalBrut;
    }

    public void afisareComanda() {
        System.out.println("Detalii comanda:");
        double totalBrut = calculareTotalBrut();

        for (Map.Entry<Produs, Integer> entry : articole.entrySet()) {
            final Produs produs = entry.getKey();
            final int cantitate = entry.getValue();
            final double subtotalProdus = produs.getPret() * cantitate;
            System.out.printf("%dx %s (%.2f RON) - %.2f RON\n",
                    cantitate, produs.getNume(), produs.getPret(), subtotalProdus);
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