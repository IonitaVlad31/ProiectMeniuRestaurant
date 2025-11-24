package org.example;

import java.util.*;
import java.util.stream.Collectors;

public class Meniu {
    private final Map<Categorie, List<Produs>> produsePeCategorie = new EnumMap<>(Categorie.class);

    public Meniu() {
        for (Categorie categorie : Categorie.values()) {
            produsePeCategorie.put(categorie, new ArrayList<>());
        }
    }

    // Adauga un produs intr-o categorie specificata
    public void adaugaProdus(Categorie categorie, Produs produs) {
        produsePeCategorie.get(categorie).add(produs);
    }

    // Returneaza lista de produse dintr-o categorie specificata
    public List<Produs> getProduseDinCategorie(Categorie categorie) {
        return produsePeCategorie.get(categorie);
    }

    // Returneaza lista de produse vegetariene sortate alfabetic dupa nume
    public List<Produs> getProduseVegetarieneSortateAlfabetic() {
        return produsePeCategorie.values().stream()
                .flatMap(List::stream)
                .filter(Produs::isVegetarian)
                .sorted(Comparator.comparing(Produs::getNume))
                .collect(Collectors.toList());
    }

    // Calculeaza pretul mediu al deserturilor din meniu
    public OptionalDouble getPretMediuDeserturi() {
        List<Produs> deserturi = produsePeCategorie.get(Categorie.DESERT);
        if(deserturi == null || deserturi.isEmpty()) {
            return OptionalDouble.empty();
        }
        return deserturi.stream()
                .mapToDouble(Produs::getPret)
                .average();
    }

    // Verifica daca exista un produs mai scump decat pretul specificat
    public boolean existaProdusMaiScumpDecat(double pret) {
        return produsePeCategorie.values().stream()
                .flatMap(List::stream)
                .anyMatch(produs -> produs.getPret() > pret);
    }

    public boolean existaProdusPeste100Ron() {
        return existaProdusMaiScumpDecat(100.0);
    }

    public Optional<Produs> cautaProdusDupaNume(String nume) {
        if(nume == null || nume.isEmpty()) {
            return Optional.empty();
        }
        String numeCautat = nume.trim().toLowerCase();
        return produsePeCategorie.values().stream()
                .flatMap(List::stream)
                .filter(produs -> produs.getNume().equalsIgnoreCase(numeCautat)).findFirst();
    }

}
