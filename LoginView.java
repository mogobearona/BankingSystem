package banking;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.util.function.BiConsumer;



public class LoginView {
    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Button loginButton = new Button("Login");
    private final Button registerButton = new Button("Register");
    private final Label statusLabel = new Label();
    private final Scene scene;

    public LoginView() {
        Label titleLabel = new Label("Banking System Login");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("Username:"), 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(new Label("Password:"), 0, 1);
        grid.add(passwordField, 1, 1);

        HBox buttonBox = new HBox(10, loginButton, registerButton);
        buttonBox.setAlignment(Pos.CENTER);

        VBox root = new VBox(15, titleLabel, grid, buttonBox, statusLabel);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        this.scene = new Scene(root, 400, 300);
    }

    public Scene getScene() {
        return scene;
    }

    
    public void setOnLogin(BiConsumer<String, String> handler) {
        loginButton.setOnAction(e -> handler.accept(usernameField.getText(), passwordField.getText()));
    }

    public void setOnRegister(Runnable handler) {
        registerButton.setOnAction(e -> handler.run());
    }

    public void displayResult(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setStyle(isError ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
    }

    public void clearInputs() {
        usernameField.clear();
        passwordField.clear();
    }
}
