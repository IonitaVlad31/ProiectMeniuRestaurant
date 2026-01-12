package org.example.GUI;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.Produs;
import org.example.Mancare;
import org.example.Bautura;
import org.example.repository.ProdusRepository;

import java.util.List;
import java.util.stream.Collectors;

public class ClientGUI {

    private ProdusRepository repo = new ProdusRepository();
    public ListView<Produs> listView;
    private List<Produs> toateProdusele; // preferabil deoarece ne va arata toate produsele care contin numele din cautare in orice pozitie

    private TextField txtCautare;
    private CheckBox checkVegetarian;
    private ComboBox<String> comboTip;
    private TextField txtPretMin;
    private TextField txtPretMax;

    public void start(Stage stage) {
        stage.setTitle("Meniu Restaurant - Mod Client");

        toateProdusele = repo.getToateProdusele();

        listView = new ListView<>();
        updateList(toateProdusele);

        Label lblNume = new Label("Selectează un produs");
        lblNume.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label lblDetalii = new Label();
        lblDetalii.setWrapText(true);

        VBox detaliiPane = new VBox(10, lblNume, lblDetalii);
        detaliiPane.setPadding(new Insets(20));
        detaliiPane.setPrefWidth(300);

        listView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                lblNume.setText(newVal.getNume());
                lblDetalii.setText(newVal.getDetalii() + "\nPreț: " + newVal.getPret() + " RON");
            }
        });

        HBox filterBar = createFilterBar();

        BorderPane root = new BorderPane();
        root.setTop(filterBar);
        root.setLeft(listView);
        root.setCenter(detaliiPane);

        Scene scene = new Scene(root, 900, 500);
        stage.setScene(scene);
        stage.show();
    }

    private HBox createFilterBar() {

        txtCautare = new TextField();
        txtCautare.setPromptText("Cauta nume...");
        txtCautare.setOnKeyReleased(e -> aplicaFiltre());

        checkVegetarian = new CheckBox("Doar Vegetarian");
        checkVegetarian.setOnAction(e -> aplicaFiltre());

        comboTip = new ComboBox<>();
        comboTip.getItems().addAll("Toate", "Mancare", "Bautura");
        comboTip.setValue("Toate");
        comboTip.setOnAction(e -> aplicaFiltre());

        txtPretMin = new TextField(); txtPretMin.setPromptText("Min"); txtPretMin.setPrefWidth(50);
        txtPretMax = new TextField(); txtPretMax.setPromptText("Max"); txtPretMax.setPrefWidth(50);
        Button btnAplicaPret = new Button("Aplica Pret");
        btnAplicaPret.setOnAction(e -> aplicaFiltre());

        HBox hbox = new HBox(10,
                new Label("Cauta:"), txtCautare,
                new Label("Tip:"), comboTip,
                checkVegetarian,
                new Label("Pret:"), txtPretMin, new Label("-"), txtPretMax, btnAplicaPret
        );
        hbox.setPadding( new Insets(10));
        hbox.setAlignment(Pos.CENTER_LEFT);
        hbox.setStyle("-fx-background-color: #f0f0f0;");
        return hbox;
    }

    private void aplicaFiltre() {
        String cautare = txtCautare.getText().toLowerCase();
        boolean doarVegetarian = checkVegetarian.isSelected();
        String tipSelectat = comboTip.getValue();

        double pretMin = txtPretMin.getText().isEmpty() ? 0 : Double.parseDouble(txtPretMin.getText());
        double pretMax = txtPretMax.getText().isEmpty() ? 10000 : Double.parseDouble(txtPretMax.getText());

        List<Produs> listaFiltrata = toateProdusele.stream()
                .filter(p -> p.getNume().toLowerCase().contains(cautare))
                .filter(p -> !doarVegetarian || p.isVegetarian())
                .filter(p -> p.getPret() >= pretMin && p.getPret() <= pretMax)
                .filter(p -> {
                    if (tipSelectat.equals("Toate")) return true;
                    if (tipSelectat.equals("Mancare")) return p instanceof Mancare;
                    if (tipSelectat.equals("Bautura")) return p instanceof Bautura;
                    return true;
                })
                .collect(Collectors.toList());

        updateList(listaFiltrata);
    }

    private void updateList(List<Produs> produse) {
        listView.setItems(FXCollections.observableArrayList(produse));
    }
}
