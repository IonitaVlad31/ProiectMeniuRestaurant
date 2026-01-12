package org.example.GUI;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.example.*;
import org.example.repository.ComandaRepository;
import org.example.repository.ProdusRepository;
import org.example.strategii.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.ArrayList;
import java.util.List;

public class OspatarGUI {

    private User ospatarLogat;
    private ProdusRepository produsRepo = new ProdusRepository();
    private ComandaRepository comandaRepo = new ComandaRepository();

    private Comanda comandaCurenta;
    private ListView<Produs> listaMeniu;
    private ListView<String> listaCos;
    private Label lblTotal;
    private Label lblMasaInfo;

    private ComboBox<String> comboOferte;
    private ComboBox<Integer> comboMese;

    public OspatarGUI(User user) {
        this.ospatarLogat = user;
    }

    public void start(Stage stage) {
        stage.setTitle("Interfata Ospatar - Logat ca: " + ospatarLogat.getUsername());

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab tabComanda = new Tab("Comanda Noua");
        tabComanda.setContent(createContentComanda());

        Tab tabIstoric = new Tab("Istoric Comenzi");
        tabIstoric.setContent(createContentIstoric());

        tabPane.getTabs().addAll(tabComanda, tabIstoric);

        Scene scene = new Scene(tabPane, 900, 600);
        stage.setScene(scene);
        stage.show();
    }

    private BorderPane createContentComanda() {
        lblMasaInfo = new Label("Masa selectata: NICIUNA");
        lblMasaInfo.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        ComboBox<Integer> comboMese = new ComboBox<>();
        comboMese.getItems().addAll(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        comboMese.setPromptText("Alege masa");

        Button btnMasaNoua = new Button("Incepe Comanda");
        btnMasaNoua.setOnAction(e -> {
            if(comboMese.getValue() != null) {
                initComandaNoua(comboMese.getValue());
            } else {
                new Alert(Alert.AlertType.WARNING, "Selecteaza numarul mesei!").show();
            }
        });

        HBox topBar = new HBox(10, new Label("Sala de Mese:"), comboMese, btnMasaNoua, lblMasaInfo);
        topBar.setPadding(new Insets(10));
        topBar.setStyle("-fx-background-color: #ddd;");

        listaMeniu = new ListView<>();
        listaMeniu.setItems(FXCollections.observableArrayList(produsRepo.getToateProdusele()));

        listaMeniu.setOnMouseClicked(e -> {
            if(e.getClickCount() == 2 && comandaCurenta != null) {
                Produs p = listaMeniu.getSelectionModel().getSelectedItem();
                if (p != null) {
                    adaugaInCos(p);
                }
            }
        });

        VBox leftPane = new VBox(5, new Label("Meniu (Dublu-click pentru adaugare):"), listaMeniu);
        leftPane.setPadding(new Insets(10));

        listaCos = new ListView<>();

        Button btnMinus = new Button("-1 Cantitate");
        btnMinus.setStyle("-fx-background-color: #FFC107; -fx-text-fill: black; -fx-font-weight: bold;");
        btnMinus.setMaxWidth(Double.MAX_VALUE);

        btnMinus.setOnAction(e -> {
            int index = listaCos.getSelectionModel().getSelectedIndex();

            if (index >= 0 && index < comandaCurenta.getItems().size()) {
                ComandaItem itemSelectat = comandaCurenta.getItems().get(index);
                comandaCurenta.scadeProdus(itemSelectat.getProdus());
                recalculeazaTotal();
                if (index < comandaCurenta.getItems().size()) {
                    listaCos.getSelectionModel().select(index);
                }
            } else {
                new Alert(Alert.AlertType.WARNING, "Selecteaza un produs valid pentru a scadea cantitatea!").show();
            }
        });

        Button btnSterge = new Button("Sterge Linie Selectata");
        btnSterge.setStyle("-fx-background-color: orange; -fx-text-fill: white;");
        btnSterge.setMaxWidth(Double.MAX_VALUE);

        btnSterge.setOnAction(e -> {
            int index = listaCos.getSelectionModel().getSelectedIndex();

            if (index >= 0 && index < comandaCurenta.getItems().size()) {
                comandaCurenta.getItems().remove(index);
                recalculeazaTotal();
            } else {
                new Alert(Alert.AlertType.WARNING, "Selecteaza un produs valid pentru stergere!").show();
            }
        });

        lblTotal = new Label("Total: 0.00 RON");
        lblTotal.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        comboOferte = new ComboBox<>();
        comboOferte.getItems().addAll("Fara Oferta", "Happy Hour", "Meal Deal", "Party Pack");
        comboOferte.setValue("Fara Oferta");
        comboOferte.setOnAction(e -> recalculeazaTotal());

        Button btnTrimite = new Button("TRIMITE COMANDA");
        btnTrimite.setStyle("-fx-background-color: green; -fx-text-fill: white;");
        btnTrimite.setMaxWidth(Double.MAX_VALUE);
        btnTrimite.setOnAction(e -> salveazaComanda());

        VBox rightPane = new VBox(10, new Label("Comanda Curenta:"), listaCos,
                new HBox(5, btnMinus, btnSterge), new Separator(),
                new Label("Aplica Oferta:"), comboOferte, lblTotal, btnTrimite);
        rightPane.setPadding(new Insets(10));
        rightPane.setPrefWidth(300);

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setLeft(leftPane);
        root.setRight(rightPane);

        return root;
    }

    // Metoda NOUĂ pentru Istoric
    private VBox createContentIstoric() {
        TableView<Comanda> table = new TableView<>();

        TableColumn<Comanda, Long> colId = new TableColumn<>("ID Comanda");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Comanda, Double> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        TableColumn<Comanda, String> colData = new TableColumn<>("Data");
        colData.setCellValueFactory(new PropertyValueFactory<>("dataOra"));

        table.getColumns().addAll(colId, colTotal, colData);

        Button btnRefresh = new Button("Reimprospateaza Istoric");
        btnRefresh.setOnAction(e -> {
            table.setItems(FXCollections.observableArrayList(comandaRepo.getComenziDupaUser(ospatarLogat)));
        });

        btnRefresh.fire();

        VBox vbox = new VBox(10, new Label("Vanzarile mele:"), btnRefresh, table);
        vbox.setPadding(new Insets(10));
        return vbox;
    }

    private void initComandaNoua(int masa) {
        this.comandaCurenta = new Comanda();
        this.comandaCurenta.setNumarMasa(masa);
        this.comandaCurenta.setUser(ospatarLogat);

        lblMasaInfo.setText("Comanda deschisa pentru Masa " + masa);
        listaCos.getItems().clear();
        lblTotal.setText("Total: 0.00 RON");
    }

    private void adaugaInCos(Produs produs) {
        comandaCurenta.adaugaProdus(produs, 1);
        recalculeazaTotal();
    }

    private void recalculeazaTotal() {
        if (comandaCurenta == null) return;

        String oferta = comboOferte.getValue();

        if (oferta.equals("Happy Hour") && !ConfigOferte.HAPPY_HOUR_ACTIV) {
            new Alert(Alert.AlertType.WARNING, "Oferta Happy Hour a fost dezactivata de Manager!").show();
            comboOferte.setValue("Fara Oferta");
            oferta = "Fara Oferta";
        } else if (oferta.equals("Meal Deal") && !ConfigOferte.MEAL_DEAL_ACTIV) {
            new Alert(Alert.AlertType.WARNING, "Oferta Meal Deal a fost dezactivata de Manager!").show();
            comboOferte.setValue("Fara Oferta");
            oferta = "Fara Oferta";
        } else if (oferta.equals("Party Pack") && !ConfigOferte.PARTY_PACK_ACTIV) {
            new Alert(Alert.AlertType.WARNING, "Oferta Party Pack a fost dezactivata!").show();
            comboOferte.setValue("Fara Oferta");
            oferta = "Fara Oferta";
        }

        if(oferta.equals("Happy Hour")) comandaCurenta.setStrategie(new StrategieHappyHour());
        else if(oferta.equals("Meal Deal")) comandaCurenta.setStrategie(new StrategieMealDeal());
        else if(oferta.equals("Party Pack")) comandaCurenta.setStrategie(new StrategiePartyPack());
        else comandaCurenta.setStrategie(null);

        listaCos.getItems().clear();
        for (ComandaItem item : comandaCurenta.getItems()) {
            listaCos.getItems().add(item.toString());
        }

        double totalBrut = comandaCurenta.calculareTotalBrut();
        double reducere = (comandaCurenta.getStrategie() != null) ?
                comandaCurenta.getStrategie().calculareReducere(comandaCurenta) : 0.0;

        if (reducere > 0) {
            listaCos.getItems().add("----------------");
            listaCos.getItems().add("REDUCERE: -" + String.format("%.2f", reducere));
        }

        double totalFinal = totalBrut - reducere;
        lblTotal.setText(String.format("Total: %.2f RON", totalFinal));
        comandaCurenta.setTotal(totalFinal);
    }

    private void salveazaComanda() {
        if(comandaCurenta == null || comandaCurenta.getItems().isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Cosul este gol!").show();
            return;
        }

        try {
            comandaRepo.salveazaComanda(comandaCurenta);
            new Alert(Alert.AlertType.INFORMATION, "Comanda trimisa la bucatarie!").show();

            comandaCurenta = null;
            listaCos.getItems().clear();
            lblMasaInfo.setText("Masa selectata: NICIUNA");
            lblTotal.setText("Total: 0.00 RON");

        } catch (Exception ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Eroare la salvare: " + ex.getMessage()).show();
        }
    }
}
