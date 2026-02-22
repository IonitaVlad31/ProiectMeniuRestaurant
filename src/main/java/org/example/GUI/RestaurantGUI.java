package org.example.GUI;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;
import javafx.application.Application;
import javafx.collections.ObservableList;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import java.io.File;
import java.util.ArrayList;
import java.io.IOException;
import com.fasterxml.jackson.core.type.TypeReference;
import java.util.List;
import com.fasterxml.jackson.databind.DeserializationFeature;
import org.example.*;
import org.example.repository.ProdusRepository;

public class RestaurantGUI extends Application {

    private ProdusRepository repo = new ProdusRepository();

    @Override
    public void start(Stage primaryStage) {

        MenuBar menuBar = new MenuBar();

        Menu fileMenu = new Menu("File");

        MenuItem exportItem = new MenuItem("Export JSON");
        MenuItem importItem = new MenuItem("Import JSON");

        ObservableList<Produs> listaProduse = FXCollections.observableArrayList(repo.getToateProdusele());
        ListView<Produs> listView = new ListView<>(listaProduse);
        listView.setPrefWidth(200);

        exportItem.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Salveaza Meniul");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON Files", "*.json"));
            File file = fileChooser.showSaveDialog(primaryStage);

            if(file != null) {
                ObjectMapper mapper = new ObjectMapper();
                mapper.enable(SerializationFeature.INDENT_OUTPUT);

                try {
                    mapper.writerFor(new TypeReference<List<Produs>>(){})
                            .writeValue(file, new ArrayList<>(listaProduse));
                    System.out.println("Meniul a fost exportat cu succes in " + file.getAbsolutePath());
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        });

        importItem.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Importa Meniul");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON Files", "*.json"));
            File file = fileChooser.showOpenDialog(primaryStage);

            if(file != null) {
                ObjectMapper mapper = new ObjectMapper();
                mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                try {
                    List<Produs> produseImportate = mapper.readValue(file, new TypeReference<List<Produs>>(){});

                    for(Produs p : produseImportate) {
                        p.setId(null);
                        repo.adaugaProdus(p);
                    }

                    listaProduse.setAll(repo.getToateProdusele());

                    System.out.println("Import realizat cu succes! S-au adaugat " + produseImportate.size() + " produse.");

                } catch (IOException ex) {
                    System.err.println("Eroare la import!");
                    ex.printStackTrace();
                }
            }
        });

        fileMenu.getItems().addAll(exportItem, importItem);
        menuBar.getMenus().add(fileMenu);

        if(repo.getToateProdusele().isEmpty()) {
            repo.adaugaProdus(new Mancare("Pizza Margherita", 35.0, 450, true));
            repo.adaugaProdus(new Mancare("Burger Vita", 45.0, 350, false));
            repo.adaugaProdus(new Bautura("Cola", 7.0, 330, false));
            repo.adaugaProdus(new Mancare("Pizza Diavola", 40.0, 500, false));
            repo.adaugaProdus(new Mancare("Pizza Prosciutto", 38.0, 480, false));
            repo.adaugaProdus(new Mancare("Burger Pui", 36.0, 300, true));
            repo.adaugaProdus(new Mancare("Burger Post", 30.0, 320, true));
            repo.adaugaProdus(new Bautura("Limonada", 18.0, 600, false));
            repo.adaugaProdus(new Bautura("Apa Minerala", 5.0, 500, false));
            repo.adaugaProdus(new Bautura("Apa plata", 4.0, 500, false));
            repo.adaugaProdus(new Bautura("Fanta", 8.0, 330, false));
            repo.adaugaProdus(new Mancare("Paste Carbonara", 42.0, 400, false));
            repo.adaugaProdus(new Mancare("Paste Bolognese", 40.0, 420, false));
            repo.adaugaProdus(new Mancare("Salata Caesar", 28.0, 250, false));
            repo.adaugaProdus(new Mancare("Salata de Pui", 30.0, 300, false));
            repo.adaugaProdus(new Mancare("Musaca", 32.0, 350, false));
            repo.adaugaProdus(new Bautura("Ceai de fructe", 10.0, 400, false));
            repo.adaugaProdus(new Bautura("Vin Rosu", 25.0, 150, true));

            listaProduse.setAll(repo.getToateProdusele());
        }


        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(20));

        Label lblNume = new Label("Nume Produs:");
        TextField txtNume = new TextField();
        txtNume.setEditable(false);

        Label lblPret = new Label("Pret:");
        TextField txtPret = new TextField();

        Label lblTip = new Label("Detalii:");
        Label lblInfo = new Label("-");

        form.add(lblNume, 0, 0);
        form.add(txtNume, 1, 0);

        form.add(lblPret, 0, 1);
        form.add(txtPret, 1, 1);

        form.add(lblTip, 0, 2);
        form.add(lblInfo, 1, 2);

        BorderPane root = new BorderPane();
        root.setTop(menuBar);
        root.setLeft(listView);
        root.setCenter(form);

        listView.getSelectionModel().selectedItemProperty().addListener((obs, vechiulProdus, noulProdus) -> {
            if( noulProdus != null){
                txtNume.setText(noulProdus.getNume());
                lblInfo.setText(noulProdus.getDetalii());
                txtPret.setText(String.format("%.2f", noulProdus.getPret()));
            }
        });

        txtPret.textProperty().addListener((obs, vechiulText, noulText) -> {
            Produs produsSelectat = listView.getSelectionModel().getSelectedItem();

            if (produsSelectat != null && noulText != null && !noulText.isEmpty()) {
                try {
                    double pretNou = Double.parseDouble(noulText);
                    produsSelectat.setPret(pretNou);

                    repo.actualizeazaProdus(produsSelectat);
                } catch (NumberFormatException e) {
                    System.out.println("Pret invalid!");
                }
            }
        });

        Scene scene = new Scene(root, 700, 400);
        primaryStage.setTitle("Restaurant La Andrei - Management");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    @Override
    public void stop() {
        repo.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
