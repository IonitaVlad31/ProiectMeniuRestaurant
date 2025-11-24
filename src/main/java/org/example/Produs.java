package org.example;

public sealed abstract class Produs permits Mancare, Bautura {
    private final String nume;
    private final double pret;

    public Produs(String nume, double pret) {
        this.nume = nume;
        this.pret = pret;
    }

    public String getNume() {
        return nume;
    }

    public double getPret() {
        return pret;
    }

    public abstract String getDetalii();

    public abstract boolean isVegetarian();
}
