package org.example;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;

@Entity
@DiscriminatorValue("BAUTURA")
public class Bautura extends Produs {
    @Column(name = "volum")
    private int volum;

    @Column(name = "este_alcoolica")
    private boolean esteAlcoolica;

    public Bautura() {}

    public Bautura(String nume, double pret, int volum, boolean esteAlcoolica) {
        super(nume, pret);
        this.volum = volum;
        this.esteAlcoolica = esteAlcoolica;
    }

    public int getVolum() { return volum; }
    public void setVolum(int volum) { this.volum = volum; }


    public boolean isEsteAlcoolica() { return esteAlcoolica; }
    public void setEsteAlcoolica(boolean esteAlcoolica) { this.esteAlcoolica = esteAlcoolica; }

    @JsonIgnore
    public IntegerProperty getVolumProperty() { return new SimpleIntegerProperty(volum); }

    @JsonIgnore
    public BooleanProperty getEsteAlcoolicaProperty() { return new SimpleBooleanProperty(esteAlcoolica); }

    @Override
    public String getDetalii() {
        return "Bautura: " + getNume() + " - " + getPret() + " RON - Volum: " + volum + "ml" +
                (isEsteAlcoolica() ? " (Alcoolica)" : " (Non-alcoolica)");
    }

    @Override
    public boolean isVegetarian() {
        // Bauturile sunt considerate vegetariene
        return true;
    }
}
