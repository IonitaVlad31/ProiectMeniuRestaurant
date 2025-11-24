package org.example.export;

import com.google.gson.GsonBuilder;
import org.example.Produs;
import java.util.List;
import com.google.gson.Gson;
import java.io.FileWriter;
import java.io.IOException;

public class MeniuExporter {

    private MeniuExporter() {
    }

    public static void exportMeniuToJson(List<Produs> meniu, String filePath) {
        Gson gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();
        String json = gson.toJson(meniu);

        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write(json);
            System.out.println("Meniul a fost exportat cu succes în fișierul: " + filePath);
        } catch (IOException e) {
            System.out.println("Eroare la exportarea meniului în fișier: " + e.getMessage());
            System.out.println("Mesaj tehnic: " + e.getMessage());
            // nu aruncam mai departe, doar informam utilizatorul
        }
    }
}
