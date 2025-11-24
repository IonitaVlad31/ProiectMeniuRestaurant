package org.example;

public final class Bautura extends Produs {
    private final int volum;
    private final boolean esteAlcoolica;

    public Bautura(String nume, double pret, int volum, boolean esteAlcoolica) {
        super(nume, pret);
        this.volum = volum;
        this.esteAlcoolica = esteAlcoolica;
    }

    public int getVolum() {
        return volum;
    }

    public boolean isEsteAlcoolica() {
        return esteAlcoolica;
    }

    @Override
    public String getDetalii() {
        return String.format("> %s - %.1f RON - Volum: %dml", getNume(), getPret(), volum);
    }

    @Override
    public boolean isVegetarian() {
        // Bauturile sunt considerate vegetariene
        return true;
    }
}
