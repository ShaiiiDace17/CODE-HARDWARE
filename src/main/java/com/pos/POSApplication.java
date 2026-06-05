package com.pos;

import com.pos.controller.LoginController;
import com.pos.service.UserService;
import com.pos.util.DatabaseConnection;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class POSApplication extends Application {

    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        primaryStage.setUserData(this);

        // Initialize database and ensure default users exist
        try {
            DatabaseConnection.initializeDatabase();
            UserService.ensureDefaultUsers();
        } catch (Exception e) {
            e.printStackTrace();
        }

        showLoginScreen();

        primaryStage.setOnCloseRequest(e -> {
            DatabaseConnection.closeConnection();
        });
    }

    public void showLoginScreen() {
        Scene scene = new LoginController(primaryStage).getScene();
        primaryStage.setScene(scene);
        primaryStage.setTitle("POS System - Login");
        primaryStage.show();
    }

    private void openDashboard(com.pos.model.User user) {
        if ("ADMIN".equals(user.getRole())) {
            com.pos.controller.AdminController adminController = new com.pos.controller.AdminController(primaryStage, user);
            Scene scene = adminController.getScene();
            primaryStage.setScene(scene);
            primaryStage.setTitle("POS System - Admin Dashboard");
        } else if ("CASHIER".equals(user.getRole())) {
            com.pos.controller.CashierController cashierController = new com.pos.controller.CashierController(primaryStage, user);
            Scene scene = cashierController.getScene();
            primaryStage.setScene(scene);
            primaryStage.setTitle("POS System - Point of Sale");
        } else if ("CUSTOMER".equals(user.getRole())) {
            com.pos.controller.CustomerController customerController = new com.pos.controller.CustomerController(primaryStage, user);
            Scene scene = customerController.getScene();
            primaryStage.setScene(scene);
            primaryStage.setTitle("POS System - Customer Portal");
        }
    }

    public static void main(String[] args) {
        launch();
    }
}
