package org.example.GUI;

import javafx.application.Application;
import org.example.User;
import org.example.UserRole;
import org.example.repository.UserRepository;

public class Launcher {
    public static void main(String[] args) {
        UserRepository userRepo = new UserRepository();

        if (userRepo.gasesteDupaUsername("admin") == null) {
            System.out.println("Creez contul de ADMIN...");
            userRepo.adaugaUser(new User("admin", "admin123", UserRole.ADMIN));
        }

        if (userRepo.gasesteDupaUsername("ospatar1") == null) {
            System.out.println("Creez contul de OSPATAR...");
            userRepo.adaugaUser(new User("ospatar1", "1234", UserRole.OSPATAR));
        }

        userRepo.close();

        Application.launch(LoginGUI.class, args);
//        Application.launch(RestaurantGUI.class, args);
    }
}
