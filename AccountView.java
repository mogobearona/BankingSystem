package banking;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class AccountView {
    private final ComboBox<String> accountSelector = new ComboBox<>();
    private final Label balanceLabel = new Label("Balance: BWP 0.00");
    private final TextField amountField = new TextField();
    private final Button depositButton = new Button("Deposit");
    private final Button withdrawButton = new Button("Withdraw");
    private final Button payInterestButton = new Button("Process Monthly Interest");

    private final ComboBox<String> newAccountTypeBox = new ComboBox<>();
    private final TextField initialDepositField = new TextField();
    private final TextField employerIdField = new TextField();
    private final TextField employerNameField = new TextField();
    private final Button openAccountButton = new Button("Open Account");

    private final TextArea receiptAndHistoryArea = new TextArea();
    private final Button logoutButton = new Button("Logout");
    private final Scene scene;

    public AccountView() {
        
        Label header = new Label("Customer Account Dashboard");
        header.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox topBar = new HBox(10, header, spacer, logoutButton);

       
        accountSelector.setPromptText("Select Account");
        amountField.setPromptText("Enter Amount (BWP)");
        HBox opsRow = new HBox(10, new Label("Account:"), accountSelector, balanceLabel);
        HBox actionRow = new HBox(10, amountField, depositButton, withdrawButton, payInterestButton);
        VBox transactionPane = new VBox(10, new Label("Account Transactions"), opsRow, actionRow);
        transactionPane.setStyle("-fx-border-color: #cccccc; -fx-padding: 10;");

        
        newAccountTypeBox.getItems().addAll("Savings", "Investment", "Cheque");
        newAccountTypeBox.setPromptText("Account Type");
        initialDepositField.setPromptText("Initial Deposit (Min 500 for Investment)");
        employerIdField.setPromptText("Employer ID (Cheque only)");
        employerNameField.setPromptText("Employer Name (Cheque only)");

        GridPane openAccGrid = new GridPane();
        openAccGrid.setHgap(10);
        openAccGrid.setVgap(8);
        openAccGrid.add(new Label("Type:"), 0, 0);
        openAccGrid.add(newAccountTypeBox, 1, 0);
        openAccGrid.add(new Label("Initial Deposit:"), 2, 0);
        openAccGrid.add(initialDepositField, 3, 0);
        openAccGrid.add(new Label("Employer ID:"), 0, 1);
        openAccGrid.add(employerIdField, 1, 1);
        openAccGrid.add(new Label("Employer Name:"), 2, 1);
        openAccGrid.add(employerNameField, 3, 1);
        openAccGrid.add(openAccountButton, 3, 2);

        VBox openAccPane = new VBox(10, new Label("Open New Account"), openAccGrid);
        openAccPane.setStyle("-fx-border-color: #cccccc; -fx-padding: 10;");

        
        receiptAndHistoryArea.setEditable(false);
        receiptAndHistoryArea.setPrefHeight(160);
        VBox historyPane = new VBox(5, new Label("Receipts & Transaction History"), receiptAndHistoryArea);

        VBox root = new VBox(15, topBar, transactionPane, openAccPane, historyPane);
        root.setPadding(new Insets(20));

        this.scene = new Scene(root, 720, 520);
    }

    public void clearSession() {
        receiptAndHistoryArea.clear();
        amountField.clear();
        initialDepositField.clear();
        employerIdField.clear();
        employerNameField.clear();
        newAccountTypeBox.getSelectionModel().clearSelection();
    }

    public Scene getScene() { return scene; }

    
    public ComboBox<String> getAccountSelector() { return accountSelector; }
    public String getAmountInput() { return amountField.getText(); }
    public String getSelectedNewAccountType() { return newAccountTypeBox.getValue(); }
    public String getInitialDepositInput() { return initialDepositField.getText(); }
    public String getEmployerIdInput() { return employerIdField.getText(); }
    public String getEmployerNameInput() { return employerNameField.getText(); }

    public Button getDepositButton() { return depositButton; }
    public Button getWithdrawButton() { return withdrawButton; }
    public Button getPayInterestButton() { return payInterestButton; }
    public Button getOpenAccountButton() { return openAccountButton; }
    public Button getLogoutButton() { return logoutButton; }

    public void updateBalanceDisplay(double balance) {
        balanceLabel.setText(String.format("Balance: BWP %.2f", balance));
    }

    public void printReceiptOrHistory(String text) {
        receiptAndHistoryArea.appendText(text + "\n");
    }
}
