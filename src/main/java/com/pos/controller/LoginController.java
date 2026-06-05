package com.pos.controller;

import com.pos.model.User;
import com.pos.service.UserService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class LoginController {

    private final Stage stage;

    public LoginController(Stage stage) {
        this.stage = stage;
    }

    public Scene getScene() {

        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: #0f172a;");

        Label title = new Label("POS HARDWARE SYSTEM");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #facc15;");

        VBox card = new VBox(15);
        card.setMaxWidth(350);
        card.setPadding(new Insets(30));
        card.setAlignment(Pos.CENTER);
        card.setStyle(
                "-fx-background-color: #1e293b;" +
                "-fx-background-radius: 10;"
        );

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        styleField(usernameField);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        styleField(passwordField);

        Label message = new Label();
        message.setStyle("-fx-text-fill: #f87171;");

        Button loginBtn = new Button("LOGIN");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setStyle(
                "-fx-background-color: #3b82f6;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12;"
        );

        loginBtn.setOnAction(e -> {

            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();

            if(username.isEmpty() || password.isEmpty()) {
                message.setText("Fill all fields.");
                return;
            }

            User user = UserService.authenticateUser(username, password);

            if(user == null) {
                message.setText("Invalid username or password.");
                return;
            }

            if(!user.isActive()) {
                message.setText("Account disabled.");
                return;
            }

            String role = user.getRole();

            if(role.equalsIgnoreCase("ADMIN")) {
                stage.setScene(new AdminController(stage, user).getScene());

            } else if(role.equalsIgnoreCase("CASHIER")) {
                stage.setScene(new CashierController(stage, user).getScene());

            } else if(role.equalsIgnoreCase("CUSTOMER")) {
                stage.setScene(new CustomerController(stage, user).getScene());

            } else {
                message.setText("Invalid role.");
            }
        });

        card.getChildren().addAll(
                usernameField,
                passwordField,
                loginBtn,
                message
        );

        root.getChildren().addAll(title, card);

        return new Scene(root, 1200, 700);
    }

    private void styleField(TextField field) {

        field.setStyle(
                "-fx-background-color: #0f172a;" +
                "-fx-text-fill: white;" +
                "-fx-prompt-text-fill: gray;" +
                "-fx-border-color: #3b82f6;" +
                "-fx-padding: 10;"
        );
    }
}