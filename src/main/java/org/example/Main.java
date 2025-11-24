package org.example;

import org.example.config.AppConfig;
import org.example.config.ConfigLoader;
import org.example.strategii.StrategieHappyHour;
import org.example.export.MeniuExporter;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // incarcam configuratia din JSON
        AppConfig config;
        try {
            // incercam sa incarcam configuratia
            config = ConfigLoader.getConfig();
        } catch (Exception e) {
            // aici ajungem daca fisierul JSON nu exista sau este invalid
            System.out.println("Eroare: Fisierul de configurare nu a putut fi incarcat.");
            System.out.println("Va rugam contacati suportul tehnic.");
            System.exit(1); // iesim din aplicatie cu cod de eroare
            return; // pentru siguranta
        }

        // daca am ajuns aici, inseamna ca fisierul de configurare a fost incarcat cu succes
        List<Produs> meniu = new ArrayList<>();
        meniu.add(new Mancare("Pizza Margherita", 45.0, 450, true));
        meniu.add(new Mancare("Paste Carbonara", 52.5, 400, false));
        meniu.add(new Bautura("Limonada", 15.0, 400, false));
        meniu.add(new Bautura("Apa Plata", 8.0, 500, false));

        Produs pizza = new Mancare("Pizza Carbonara", 52.5, 400, false);
        Produs apa = new Bautura("Apa Plata", 8.0, 500, false);
        Produs limonada = new Bautura("Limonada", 15.0, 400, false);
        Produs bere = new Bautura("Bere Blonda", 12.0, 500, true);
        Produs vin = new Bautura("Vin Rosu", 25.0, 750, true);

        Comanda comanda1 = new Comanda();

        comanda1.adaugaProdus(pizza, 2);
        comanda1.adaugaProdus(apa, 1);
        comanda1.adaugaProdus(limonada, 1);
        comanda1.adaugaProdus(bere, 2);
        comanda1.adaugaProdus(vin, 1);

        System.out.println("Comanda fara oferte speciale:");
        comanda1.afisareComanda();

        System.out.println("\nEste HappyHour! Aplicam oferta speciala:");
        comanda1.setStrategie(new StrategieHappyHour());
        comanda1.afisareComanda();

        System.out.println("--- Meniul Restaurantului \"" + config.getRestaurantName() + "\" ---");
        for (Produs produs : meniu) {
            System.out.println(produs.getDetalii());
        }
        System.out.println("-".repeat(41));

        double pretFaraTVA = pizza.getPret();
        double pretCuTVAjson = pretFaraTVA * (1 + config.getTVARate());
        System.out.println("Pret Pizza Carbonara cu TVA: " + String.format("%.2f RON", pretCuTVAjson));

        String exportFilePath = "meniu_export.json";
        MeniuExporter.exportMeniuToJson(meniu, exportFilePath);
    }
}