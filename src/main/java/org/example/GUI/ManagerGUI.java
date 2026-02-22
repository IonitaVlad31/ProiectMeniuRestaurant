package org.example.GUI;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.example.*;
import org.example.repository.ComandaRepository;
import org.example.repository.ProdusRepository;
import org.example.repository.UserRepository;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javafx.concurrent.Task;
import java.util.List;
import java.util.Optional;

public class ManagerGUI {

    private ExecutorService executor = Executors.newCachedThreadPool();

    private UserRepository userRepo = new UserRepository();
    private ProdusRepository produsRepo = new ProdusRepository();
    private ComandaRepository comandaRepo = new ComandaRepository();

    public void start(Stage stage) {
        stage.setTitle("Panou Control Manager - Restaurant La Andrei");

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        tabPane.getTabs().add(createTabPersonal());
        tabPane.getTabs().add(createTabMeniu(stage));
        tabPane.getTabs().add(createTabIstoric());
        tabPane.getTabs().add(createTabOferte());

        Scene scene = new Scene(tabPane, 900, 600);
        stage.setScene(scene);
        stage.show();
    }

    private Tab createTabPersonal() {
        Tab tab = new Tab("Gestiune Personal");

        TableView<User> table = new TableView<>();

        TableColumn<User, Long> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<User, String> colUsername = new TableColumn<>("Username");
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));

        table.getColumns().addAll(colId, colUsername);
        refreshPersonalTable(table);

        TextField txtUsername = new TextField(); txtUsername.setPromptText("Username nou");
        PasswordField txtPassword = new PasswordField(); txtPassword.setPromptText("Parola");
        Button btnAdauga = new Button("Adauga Ospatar");

        btnAdauga.setOnAction(e -> {
            if (!txtUsername.getText().isEmpty() && !txtPassword.getText().isEmpty()) {
                User u = new User(txtUsername.getText(), txtPassword.getText(), UserRole.OSPATAR);
                userRepo.adaugaUser(u);
                refreshPersonalTable(table);
                txtUsername.clear(); txtPassword.clear();
            }
        });

        Button btnDelete = new Button("Sterge Ospatar");
        btnDelete.setStyle("-fx-background-color: red; -fx-text-fill: white;");
        btnDelete.setOnAction(e -> {
            User selectat = table.getSelectionModel().getSelectedItem();
            if (selectat != null) {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Confirmare Stergere");
                alert.setHeaderText("Esti sigur ca vrei sa stergi ospatarul " + selectat.getUsername() + "?");
                alert.setContentText("ATENTIE: Se vor sterge si comenzile asociate acestuia!");

                Optional<ButtonType> result = alert.showAndWait();
                if (result.isPresent() && result.get() == ButtonType.OK) {
                    userRepo.stergeUser(selectat);
                    refreshPersonalTable(table);
                }
            }
        });

        HBox controls = new HBox(10, txtUsername, txtPassword, btnAdauga, new Separator(), btnDelete);
        controls.setPadding(new Insets(10));

        VBox layout = new VBox(10, table, controls);
        layout.setPadding(new Insets(10));
        tab.setContent(layout);
        return tab;
    }

    private void refreshPersonalTable(TableView<User> table) {
        table.setItems(FXCollections.observableArrayList(userRepo.getTotiOspatarii()));
    }

    private Tab createTabMeniu(Stage stage) {
        Tab tab = new Tab("Gestiune Meniu");

        TableView<Produs> table = new TableView<>();
        TableColumn<Produs, String> colNume = new TableColumn<>("Nume");
        colNume.setCellValueFactory(new PropertyValueFactory<>("nume"));
        TableColumn<Produs, Double> colPret = new TableColumn<>("Pret");
        colPret.setCellValueFactory(new PropertyValueFactory<>("pret"));

        table.getColumns().addAll(colNume, colPret);
        Runnable refreshProduse = () ->
                table.setItems(FXCollections.observableArrayList(produsRepo.getToateProdusele()));
        refreshProduse.run();

        TextField txtNume = new TextField(); txtNume.setPromptText("Nume");
        TextField txtPret = new TextField(); txtPret.setPromptText("Pret");

        ComboBox<String> cmbTip = new ComboBox<>(FXCollections.observableArrayList("Mancare", "Bautura"));
        cmbTip.getSelectionModel().selectFirst();

        TextField txtGramaj = new TextField();
        txtGramaj.setPromptText("Gramaj (g)");
        CheckBox chkVegetarian = new CheckBox("Vegetarian");

        TextField txtVolum = new TextField();
        txtVolum.setPromptText("Volum (ml)");
        CheckBox chkAlcoolica = new CheckBox("Alcoolica");

        Runnable updateFormVisibility = () -> {
            boolean isMancare = "Mancare".equals(cmbTip.getValue());
            txtGramaj.setDisable(!isMancare);
            chkVegetarian.setDisable(!isMancare);

            txtVolum.setDisable(isMancare);
            chkAlcoolica.setDisable(isMancare);
        };
        cmbTip.setOnAction(e -> updateFormVisibility.run());
        updateFormVisibility.run();

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV == null) return;

            txtNume.setText(newV.getNume());
            txtPret.setText(String.valueOf(newV.getPret()));
        });

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                txtNume.setText(newV.getNume());
                txtPret.setText(String.valueOf(newV.getPret()));
            }
        });

        Button btnAdd = new Button("Adauga Produs");
        btnAdd.setOnAction(e -> {
            String nume = txtNume.getText() == null ? "" : txtNume.getText().trim();
            String pretText = txtPret.getText() == null ? "" : txtPret.getText().trim();

            if (nume.isEmpty() || pretText.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Completeaza Nume si Pret.").show();
                return;
            }

            final double pret;
            try {
                pret = Double.parseDouble(pretText);
            } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.ERROR, "Pret invalid.").show();
                return;
            }

            try {
                Produs produsNou;
                if ("Mancare".equals(cmbTip.getValue())) {
                    int gramaj;
                    try {
                        gramaj = Integer.parseInt(txtGramaj.getText().trim());
                    } catch (Exception ex) {
                        new Alert(Alert.AlertType.ERROR, "Gramaj invalid.").show();
                        return;
                    }
                    boolean vegetarian = chkVegetarian.isSelected();
                    produsNou = new Mancare(nume, pret, gramaj, vegetarian);
                } else {
                    int volum;
                    try {
                        volum = Integer.parseInt(txtVolum.getText().trim());
                    } catch (Exception ex) {
                        new Alert(Alert.AlertType.ERROR, "Volum invalid.").show();
                        return;
                    }
                    boolean alcoolica = chkAlcoolica.isSelected();
                    produsNou = new Bautura(nume, pret, volum, alcoolica);
                }

                produsRepo.adaugaProdus(produsNou);
                refreshProduse.run();

                txtNume.clear();
                txtPret.clear();
                txtGramaj.clear();
                txtVolum.clear();
                chkVegetarian.setSelected(false);
                chkAlcoolica.setSelected(false);
            } catch (Exception ex) {
                ex.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Eroare la salvare produs.").show();
            }
        });
        Button btnUpdate = new Button("Actualizeaza Pret/Nume");
        btnUpdate.setOnAction(e -> {
            Produs p = table.getSelectionModel().getSelectedItem();
            if (p != null) {
                p.setNume(txtNume.getText());
                p.setPret(Double.parseDouble(txtPret.getText()));
                produsRepo.actualizeazaProdus(p);
                table.refresh();
            }
        });

        Button btnDelete = new Button("Sterge Produs");
        btnDelete.setStyle("-fx-background-color: red; -fx-text-fill: white;");
        btnDelete.setOnAction(e -> {
            Produs p = table.getSelectionModel().getSelectedItem();
            if(p != null) {
                produsRepo.stergeProdus(p);
                table.getItems().remove(p);
            }
        });

        Button btnExport = new Button("Exporta Meniu JSON");
        Button btnImport = new Button("Importa Meniu JSON");

        HBox ioButtons = new HBox(10, btnExport, btnImport);
        ioButtons.setPadding(new Insets(10));
        ioButtons.setAlignment(Pos.CENTER_LEFT);

        GridPane commonRow = new GridPane();
        commonRow.setHgap(8);
        commonRow.setVgap(8);

        commonRow.add(new Label("Tip:"), 0, 0);
        commonRow.add(cmbTip, 1, 0);

        commonRow.add(new Label("Nume:"), 2, 0);
        commonRow.add(txtNume, 3, 0);

        commonRow.add(new Label("Pret:"), 4, 0);
        commonRow.add(txtPret, 5, 0);

// Row 1: two grouped blocks so labels stay near their controls
        GridPane mancareGrid = new GridPane();
        mancareGrid.setHgap(8);
        mancareGrid.setVgap(8);

        mancareGrid.add(new Label("Gramaj:"), 0, 0);
        mancareGrid.add(txtGramaj, 1, 0);
        mancareGrid.add(chkVegetarian, 2, 0);

        GridPane bauturaGrid = new GridPane();
        bauturaGrid.setHgap(8);
        bauturaGrid.setVgap(8);

        bauturaGrid.add(new Label("Volum:"), 0, 0);
        bauturaGrid.add(txtVolum, 1, 0);
        bauturaGrid.add(chkAlcoolica, 2, 0);

        HBox actions = new HBox(8, btnAdd, btnUpdate, btnDelete);
        actions.setAlignment(Pos.CENTER_LEFT);

        HBox specificsRow = new HBox(18, mancareGrid, bauturaGrid, actions);
        specificsRow.setAlignment(Pos.CENTER_LEFT);

        VBox form = new VBox(10, commonRow, specificsRow);
        form.setPadding(new Insets(10));

        txtNume.setPrefWidth(180);
        txtPret.setPrefWidth(90);
        txtGramaj.setPrefWidth(110);
        txtVolum.setPrefWidth(110);

        VBox layout = new VBox(10, table, form, new Separator(), new Label("Backup"), ioButtons);
        layout.setPadding(new Insets(10));
        tab.setContent(layout);
        return tab;
    }

    private Tab createTabIstoric() {
        Tab tab = new Tab("Istoric Global");

        TableView<Comanda> table = new TableView<>();

        TableColumn<Comanda, Long> colId = new TableColumn<>("ID Bon");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Comanda, String> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        TableColumn<Comanda, String> colData = new TableColumn<>("Data");
        colData.setCellValueFactory(new PropertyValueFactory<>("dataOra"));

        table.getColumns().addAll(colId, colTotal, colData);

        ProgressIndicator spinner = new ProgressIndicator();
        spinner.setVisible(false);
        spinner.setPrefSize(20, 20);

        Label lblStatus = new Label("");
        Button btnRefresh = new Button("Reincarca Istoric");

        btnRefresh.setOnAction(e -> {
            Task<List<Comanda>> taskIncarcare = new Task<>() {
                @Override
                protected List<Comanda> call() throws Exception {
                    updateMessage("Se conecteaza la baza de date...");

                    Thread.sleep(2000);
                    updateMessage("Se descarca comenzile...");

                    return comandaRepo.getToateComenzile();
                }
            };

            taskIncarcare.setOnSucceeded(event -> {
                table.setItems(FXCollections.observableArrayList(taskIncarcare.getValue()));
                lblStatus.textProperty().unbind();
                lblStatus.setText("Date incarcate cu succes!");
                spinner.setVisible(false);
                btnRefresh.setDisable(false);
            });

            taskIncarcare.setOnFailed(event -> {
                lblStatus.textProperty().unbind();
                lblStatus.setText("Eroare la incarcarea datelor!");
                taskIncarcare.getException().printStackTrace();
                spinner.setVisible(false);
                btnRefresh.setDisable(false);
            });

            spinner.setVisible(true);
            btnRefresh.setDisable(true);
            lblStatus.textProperty().bind(taskIncarcare.messageProperty());

            executor.submit(taskIncarcare);
        });

        HBox loadingBar = new HBox(10, btnRefresh, spinner, lblStatus);
        loadingBar.setAlignment(Pos.CENTER_LEFT);

        VBox layout = new VBox(10, loadingBar, table);
        layout.setPadding(new Insets(10));

        tab.setContent(layout);
        return tab;
    }

    private Tab createTabOferte() {
        Tab tab = new Tab("Control oferte");

        CheckBox checkHappyHour = new CheckBox("Activeaza Happy Hour");
        checkHappyHour.setSelected(true);

        CheckBox checkMealDeal = new CheckBox("Activeaza Meal Deal");
        checkMealDeal.setSelected(true);

        CheckBox checkPartyPack = new CheckBox("Activeaza Party Pack");
        checkPartyPack.setSelected(true);

        Button btnSave = new Button("Salveaza Configuratia");
        btnSave.setOnAction(e -> {
            ConfigOferte.HAPPY_HOUR_ACTIV = checkHappyHour.isSelected();
            ConfigOferte.MEAL_DEAL_ACTIV = checkMealDeal.isSelected();
            ConfigOferte.PARTY_PACK_ACTIV = checkPartyPack.isSelected();
            new Alert(Alert.AlertType.INFORMATION, "Configuratie salvata!").show();
        });

        VBox layout = new VBox(20, new Label("Bifeaza ofertele active:"), checkHappyHour, checkMealDeal, checkPartyPack, btnSave);
        layout.setPadding(new Insets(30));
        tab.setContent(layout);
        return tab;
    }
}
