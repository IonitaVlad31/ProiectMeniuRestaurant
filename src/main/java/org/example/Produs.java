package org.example;

import com.fasterxml.jackson.annotation.JsonIgnore;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonSubTypes;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tip_produs", discriminatorType = DiscriminatorType.STRING)
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "tip_produs"
)
@JsonSubTypes({
      @JsonSubTypes.Type(value = Mancare.class, name = "mancare"),
        @JsonSubTypes.Type(value = Bautura.class, name = "bautura")
})
public abstract class Produs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nume")
    private String nume;

    @Column(name = "pret")
    private Double pret;

    public Produs() {}

    public Produs(String nume, double pret) {
        this.nume = nume;
        this.pret = pret;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNume() { return nume; }
    public void setNume(String nume) { this.nume = nume; }

    public double getPret() { return pret; }
    public void setPret(double pret) { this.pret = pret; }

    @JsonIgnore
    public StringProperty numeProperty() {
        return new SimpleStringProperty(this.nume);
    }

    @JsonIgnore
    public DoubleProperty pretProperty() {
        return new SimpleDoubleProperty(this.pret);
    }

    @Override
    public String toString() { return nume; }

    public abstract String getDetalii();

    public abstract boolean isVegetarian();
}
