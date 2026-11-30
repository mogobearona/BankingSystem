package banking;

import banking.ClassDiagram.*;
import banking.Controller.*;

import java.util.ArrayList;
import java.util.List;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage primaryStage) {
        List<Customer> customers = new ArrayList<>();
        Customer demo = new Individual(1, "demo", "demo123", 71000000, "Demo", "Customer");
        demo.addAccount(new Investment(1000, 500.00));
        customers.add(demo);

        LoginView loginView = new LoginView();
        AccountView accountView = new AccountView();
        Authenticator authenticator = new Authenticator(customers);

        AccountController accountController = new AccountController(accountView, () -> {
            primaryStage.setScene(loginView.getScene());
            primaryStage.sizeToScene();
            primaryStage.setTitle("Banking System - Login");
        });

        new LoginController(loginView, authenticator, loggedInCustomer -> {
            accountController.setCurrentCustomer(loggedInCustomer);
            primaryStage.setScene(accountView.getScene());
            primaryStage.setTitle("Banking System - Accounts");
            primaryStage.sizeToScene();
        });

        primaryStage.setTitle("Banking System - Login");
        primaryStage.setScene(loginView.getScene());
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
