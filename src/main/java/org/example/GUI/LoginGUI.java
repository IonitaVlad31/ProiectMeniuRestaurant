package org.example.GUI;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.User;
import org.example.UserRole;
import org.example.repository.UserRepository;

public class LoginGUI extends Application{

    private UserRepository userRepo = new UserRepository();

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Restaurant La Andrei - Login");

        Label lblTitlu = new Label("Bine ai venit! Identifica-te:");
        lblTitlu.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TextField txtUser = new TextField();
        txtUser.setPromptText("Username");
        txtUser.setMaxWidth(200);

        PasswordField txtPass = new PasswordField();
        txtPass.setPromptText("Parola");
        txtPass.setMaxWidth(200);

        Button btnLogin = new Button("Autentificare Staff");
        Button btnGuest = new Button("Intrare ca GUEST (Client)");

        Label lblMesaj = new Label();
        lblMesaj.setStyle("-fx-text-fill: red;");

        btnGuest.setOnAction(e -> {
            deschideInterfataClient(primaryStage);
        });

        btnLogin.setOnAction(e -> {
            String user = txtUser.getText();
            String pass = txtPass.getText();

            User utilizatorGasit = userRepo.gasesteDupaUsername(user);

            if (utilizatorGasit != null && utilizatorGasit.getPassword().equals(pass)) {

                if (utilizatorGasit.getRole() == UserRole.ADMIN) {
                    deschideInterfataManager(primaryStage, utilizatorGasit);
                } else {
                    deschideInterfataOspatar(primaryStage, utilizatorGasit);
                }
            } else {
                lblMesaj.setText("Username sau parola incorecte!");
            }
        });

        VBox root = new VBox(15, lblTitlu, txtUser, txtPass, btnLogin, new Separator(), btnGuest, lblMesaj);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new javafx.geometry.Insets(20));

        Scene scene = new Scene(root, 400, 350);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void deschideInterfataClient(Stage stage) {
        try {
            new ClientGUI().start(stage);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void deschideInterfataOspatar(Stage stage, User user) {
        try {
            new OspatarGUI(user).start(stage);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void deschideInterfataManager(Stage stage, User user) {
        try {
            new ManagerGUI().start(stage);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
