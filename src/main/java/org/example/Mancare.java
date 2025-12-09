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
    @DiscriminatorValue("MANCARE")
    public class Mancare extends Produs {

        @Column(name = "gramaj")
        private int gramaj;

        @Column(name = "vegetarian")
        private boolean vegetarian;

        public Mancare() {}

        public Mancare(String nume, double pret, int gramaj, boolean vegetarian) {
            super(nume, pret);
            this.gramaj = gramaj;
            this.vegetarian = vegetarian;
        }

        public int getGramaj() {
            return gramaj;
        }
        public void setGramaj(int gramaj) { this.gramaj = gramaj; }

        public boolean isVegetarian() { return vegetarian; }
        public void setVegetarian(boolean vegetarian) { this.vegetarian = vegetarian; }

        @JsonIgnore
        public IntegerProperty gramajProperty() {
            return new SimpleIntegerProperty(this.gramaj);
        }

        @JsonIgnore
        public BooleanProperty vegetarianProperty() {
            return new SimpleBooleanProperty(this.vegetarian);
        }

        @Override
        public String getDetalii() {
            return "Mancare: " + getNume() + " - " + getPret() + " RON - Gramaj: " + gramaj + "g" +
                    (isVegetarian() ? " (Vegetarian)" : "");
        }
    }
