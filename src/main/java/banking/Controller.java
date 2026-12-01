package banking;

import banking.ClassDiagram.*;
import javafx.scene.control.*;
import java.time.LocalTime;
import java.util.List;
import java.util.function.Consumer;

public class Controller {
    public static class Authenticator {
        private final List<Customer> customers;

        public Authenticator(List<Customer> customers) {
            this.customers = customers;
        }

        public Customer findByUsername(String username) {
            if (username == null) return null;
            for (Customer c : customers) {
                if (username.equals(c.getUsername())) {
                    return c;
                }
            }
            return null;
        }

        public Customer authenticate(String username, String password) {
            Customer customer = findByUsername(username);
            if (customer != null && customer.passwordCheck(password)) {
                return customer;
            }
            return null;
        }
        public boolean registerCustomer(Customer customer){
            if (findByUsername(customer.getUsername()) != null){
                return false;
            }
            for (Customer c : customers){
                if(c.getCustomerId()== customer.getCustomerId()){
                    return false;
                }
            }
            customers.add(customer);
            return true;
        }
    }

    public static class LoginController {
        private final LoginView loginView;
        private final Authenticator authenticator;
        private final Consumer<Customer> onLoginSuccess;

        public LoginController(LoginView loginView, Authenticator authenticator, Consumer<Customer> onLoginSuccess) {
            this.loginView = loginView;
            this.authenticator = authenticator;
            this.onLoginSuccess = onLoginSuccess;
            bindEvents();
        }

        private void bindEvents() {
            loginView.setOnLogin(this::handleLogin);
            loginView.setOnRegister(this::handleRegisterPrompt);
        }

        public void handleLogin(String username, String password) {
            if (username == null || username.isBlank() || password == null || password.isEmpty()) {
                loginView.displayResult("Username and password are required.", true);
                return;
            }

            Customer authenticatedUser = authenticator.authenticate(username.trim(), password);
            if (authenticatedUser != null) {
                loginView.clearInputs();
                loginView.displayResult("Login successful.", false);
                onLoginSuccess.accept(authenticatedUser);
            } else {
                loginView.displayResult("Invalid username or password.", true);
            }
        }

        private void handleRegisterPrompt() {

                String[] details = loginView.showRegistrationForm();

                if (details == null) {
                    return;
                }

                for (String detail : details) {
                    if (detail.isBlank()) {
                        loginView.displayResult(
                                "All fields are required.", true
                        );
                        return;
                    }
                }

                try {
                    int customerId = Integer.parseInt(details[0].trim());
                    String firstName = details[1].trim();
                    String lastName = details[2].trim();
                    String username = details[3].trim();
                    String password = details[4];
                    int phoneNumber = Integer.parseInt(details[5].trim());

                    if (customerId <= 0 || phoneNumber <= 0) {
                        loginView.displayResult(
                                "Enter a valid ID and phone number.", true
                        );
                        return;
                    }

                    Customer customer = new Individual(
                            customerId,
                            username,
                            password,
                            phoneNumber,
                            firstName,
                            lastName
                    );

                    if (authenticator.registerCustomer(customer)) {
                        loginView.displayResult(
                                "Registration successful. Please log in.",
                                false
                        );
                    } else {
                        loginView.displayResult(
                                "Username or customer ID already exists.",
                                true
                        );
                    }

                } catch (NumberFormatException e) {
                    loginView.displayResult(
                            "Customer ID and phone number must be numeric.",
                            true
                    );
                }
            }
        }

    public static class AccountController {
        private final AccountView accountView;
        private final Runnable onLogout;
        private Customer currentCustomer;
        private int nextAccountNum = 1001;
        private int nextTransactionId = 5001;

        public AccountController(AccountView accountView, Runnable onLogout) {
            this.accountView = accountView;
            this.onLogout = onLogout;
            bindEvents();
        }

        public void setCurrentCustomer(Customer customer) {
            accountView.clearSession();
            this.currentCustomer = customer;
            refreshAccountList();
        }

        private void bindEvents() {
            accountView.getAccountSelector().setOnAction(e -> refreshSelectedAccountDetails());
            accountView.getDepositButton().setOnAction(e -> handleDeposit());
            accountView.getWithdrawButton().setOnAction(e -> handleWithdraw());
            accountView.getPayInterestButton().setOnAction(e -> handlePayInterest());
            accountView.getOpenAccountButton().setOnAction(e -> handleOpenAccount());
            accountView.getLogoutButton().setOnAction(e -> {
                currentCustomer = null;
                onLogout.run();
            });
        }

        private int currentTime() {
            LocalTime time = LocalTime.now();
            return time.getHour() * 100 + time.getMinute();
        }

        private Account getSelectedAccount() {
            if (currentCustomer == null) return null;
            String selected = accountView.getAccountSelector().getValue();
            if (selected == null) return null;

            for (Account acc : currentCustomer.getAccounts()) {
                String label = acc.getClass().getSimpleName() + " #" + acc.getAccountNum();
                if (label.equals(selected)) {
                    return acc;
                }
            }
            return null;
        }

        private void refreshAccountList() {
            accountView.getAccountSelector().getItems().clear();
            if (currentCustomer == null) return;

            List<Account> accounts = currentCustomer.getAccounts();
            for (Account acc : accounts) {
                accountView.getAccountSelector().getItems()
                        .add(acc.getClass().getSimpleName() + " #" + acc.getAccountNum());
            }

            if (!accounts.isEmpty()) {
                accountView.getAccountSelector().getSelectionModel().selectFirst();
            } else {
                accountView.updateBalanceDisplay(0.0);
            }
            refreshSelectedAccountDetails();
        }

        private void refreshSelectedAccountDetails() {
            Account acc = getSelectedAccount();
            if (acc != null) {
                accountView.updateBalanceDisplay(acc.getBalance());
            } else {
                accountView.updateBalanceDisplay(0.0);
            }
        }

        private Double parsePositiveAmount(String raw) {
            try {
                double value = Double.parseDouble(raw.trim());
                if (!Double.isFinite(value) || value <= 0) {
                    accountView.printReceiptOrHistory("Error: Amount must be greater than 0.");
                    return null;
                }
                return value;
            } catch (NumberFormatException | NullPointerException ex) {
                accountView.printReceiptOrHistory("Error: Please enter a valid numeric amount.");
                return null;
            }
        }

        public void handleDeposit() {
            Account acc = getSelectedAccount();
            if (acc == null) {
                accountView.printReceiptOrHistory("Error: Select an account first.");
                return;
            }
            Double amount = parsePositiveAmount(accountView.getAmountInput());
            if (amount == null) return;

            double newBalance = acc.deposit(amount);
            acc.recordTransaction(nextTransactionId++, currentTime(), "Gaborone", amount);
            accountView.updateBalanceDisplay(newBalance);
            accountView.printReceiptOrHistory(String.format(
                    "RECEIPT | Deposit BWP %.2f to %s #%d | New Balance: BWP %.2f",
                    amount, acc.getClass().getSimpleName(), acc.getAccountNum(), newBalance
            ));
        }

        public void handleWithdraw() {
            Account acc = getSelectedAccount();
            if (acc == null) {
                accountView.printReceiptOrHistory("Error: Select an account first.");
                return;
            }
            if (acc instanceof Savings) {
                accountView.printReceiptOrHistory("Error: Savings accounts do not allow withdrawals.");
                return;
            }
            Double amount = parsePositiveAmount(accountView.getAmountInput());
            if (amount == null) return;

            double previousBalance = acc.getBalance();
            double newBalance = acc.withdraw(amount);
            if (newBalance == previousBalance) {
                accountView.printReceiptOrHistory("Error: Withdrawal failed (insufficient funds).");
                return;
            }

            acc.recordTransaction(nextTransactionId++, currentTime(), "Gaborone", -amount);
            accountView.updateBalanceDisplay(newBalance);
            accountView.printReceiptOrHistory(String.format(
                    "RECEIPT | Withdraw BWP %.2f from %s #%d | New Balance: BWP %.2f",
                    amount, acc.getClass().getSimpleName(), acc.getAccountNum(), newBalance
            ));
        }

        public void handlePayInterest() {
            Account acc = getSelectedAccount();
            if (acc == null) {
                accountView.printReceiptOrHistory("Error: Select an account first.");
                return;
            }
            if (!(acc instanceof InterestBearing interestAcc)) {
                accountView.printReceiptOrHistory("Error: Selected account does not earn interest.");
                return;
            }

            double interestAmount = interestAcc.calculateInterest();
            interestAcc.payInterest();
            acc.recordTransaction(nextTransactionId++, currentTime(), "System", interestAmount);
            accountView.updateBalanceDisplay(acc.getBalance());
            accountView.printReceiptOrHistory(String.format(
                    "INTEREST PAID | +BWP %.2f on %s #%d | New Balance: BWP %.2f",
                    interestAmount, acc.getClass().getSimpleName(), acc.getAccountNum(), acc.getBalance()
            ));
        }

        public void handleOpenAccount() {
            if (currentCustomer == null) return;
            String type = accountView.getSelectedNewAccountType();
            if (type == null) {
                accountView.printReceiptOrHistory("Error: Choose an account type.");
                return;
            }

            Double initialAmount = parsePositiveAmount(accountView.getInitialDepositInput());
            if (initialAmount == null) return;

            try {
                Account created = switch (type) {
                    case "Savings" -> new Savings(nextAccountNum++, initialAmount);
                    case "Investment" -> new Investment(nextAccountNum++, initialAmount);
                    case "Cheque" -> {
                        int empId = Integer.parseInt(accountView.getEmployerIdInput().trim());
                        String empName = accountView.getEmployerNameInput().trim();
                        yield new Cheque(nextAccountNum++, initialAmount, empId, empName);
                    }
                    default -> throw new IllegalArgumentException("Unsupported account type.");
                };

                currentCustomer.addAccount(created);
                refreshAccountList();
                accountView.getAccountSelector().getSelectionModel()
                        .select(created.getClass().getSimpleName() + " #" + created.getAccountNum());
                refreshSelectedAccountDetails();
                accountView.printReceiptOrHistory(String.format(
                        "OPENED %s #%d with initial balance BWP %.2f",
                        created.getClass().getSimpleName(), created.getAccountNum(), created.getBalance()
                ));
            } catch (NumberFormatException ex) {
                accountView.printReceiptOrHistory("Error: Employer ID must be a valid integer for Cheque accounts.");
            } catch (IllegalArgumentException ex) {
                accountView.printReceiptOrHistory("Error: " + ex.getMessage());
            }
        }
    }
}
