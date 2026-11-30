package banking;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ClassDiagram {
    public interface Login {
        void showLogin();
        boolean authenticate(String username, String password);
    }

    public interface Interest {
        double calculateInterest();
        void payInterest();
    }

    public static class Transaction {
        private int transactionId;
        private LocalDate date;
        private int time;
        private String location;
        private double amount;

        public Transaction(int transactionId, LocalDate date, int time, String location, double amount) {
            this.transactionId = transactionId;
            this.date = date;
            this.time = time;
            this.location = location;
            this.amount = amount;
        }

        public int getTransactionId() { return transactionId; }
        public LocalDate getDate() { return date; }
        public int getTime() { return time; }
        public String getLocation() { return location; }
        public double getAmount() { return amount; }
    }

    public static abstract class Account {
        private int accountNum;
        protected double balance;
        private List<Transaction> transactions = new ArrayList<>();

        public Account(int accountNum, double initialBalance) {
            this.accountNum = accountNum;
            this.balance = initialBalance;
        }

        public abstract double deposit(double amount);
        public abstract double withdraw(double amount);

        public double getBalance() { return balance; }
        public int getAccountNum() { return accountNum; }
        public List<Transaction> getTransactions() { return transactions; }

        protected void recordTransaction(int id, int time, String location, double amount) {
            transactions.add(new Transaction(id, LocalDate.now(), time, location, amount));
        }
    }

    public static class Savings extends Account implements Interest {
        private double interestRate = 0.0005; 

        public Savings(int accountNum, double initialBalance) {
            super(accountNum, initialBalance);
        }

        @Override
        public double deposit(double amount) {
            if (amount > 0) balance += amount;
            return balance;
        }

        @Override
        public double withdraw(double amount) {
            throw new UnsupportedOperationException("Savings accounts do not allow withdrawals.");
        }

        @Override
        public double calculateInterest() {
            return balance * interestRate;
        }

        @Override
        public void payInterest() {
            balance += calculateInterest();
        }

        public double getInterestRate() { return interestRate; }
    }

    public static class Investment extends Account implements Interest {
        private double interestRate = 0.05; 
        private double minDeposit = 500.00; 

        public Investment(int accountNum, double initialDeposit) {
            super(accountNum, initialDeposit >= 500.00 ? initialDeposit : 0.0);
            if (initialDeposit < minDeposit) {
                throw new IllegalArgumentException("Minimum initial deposit is BWP 500.00");
            }
        }

        @Override
        public double deposit(double amount) {
            if (amount > 0) balance += amount;
            return balance;
        }

        @Override
        public double withdraw(double amount) {
            if (amount > 0 && amount <= balance) balance -= amount;
            return balance;
        }

        @Override
        public double calculateInterest() {
            return balance * interestRate;
        }

        @Override
        public void payInterest() {
            balance += calculateInterest();
        }

        public double getInterestRate() { return interestRate; }
        public double getMinDeposit() { return minDeposit; }
    }

    public static class Cheque extends Account {
        public int employerId;
        public String employerName;

        public Cheque(int accountNum, double initialBalance, int employerId, String employerName) {
            super(accountNum, initialBalance);
            if (employerName == null || employerName.isBlank() || employerId <= 0) {
                throw new IllegalArgumentException("Valid employment details are required for a Cheque account");
            }
            this.employerId = employerId;
            this.employerName = employerName;
        }

        @Override
        public double deposit(double amount) {
            if (amount > 0) balance += amount;
            return balance;
        }

        @Override
        public double withdraw(double amount) {
            if (amount > 0 && amount <= balance) balance -= amount;
            return balance;
        }
    }

    public static abstract class Customer {
        private int customerId;
        private String username;
        private String password;
        private int phoneNumber;
        private List<Account> accounts = new ArrayList<>();

        public Customer(int customerId, String username, String password, int phoneNumber) {
            this.customerId = customerId;
            this.username = username;
            this.password = password;
            this.phoneNumber = phoneNumber;
        }

        public int getCustomerId() { return customerId; }
        public String getUsername() { return username; }
        public void setPassword(String password) { this.password = password; }
        public void setPhoneNumber(int phoneNumber) { this.phoneNumber = phoneNumber; }
        public boolean passwordCheck(String inputPassword) { return this.password.equals(inputPassword); }
        public List<Account> getAccounts() { return accounts; }
        public void addAccount(Account account) { accounts.add(account); }
    }

    public static class Individual extends Customer {
        private String firstName;
        private String lastName;

        public Individual(int customerId, String username, String password, int phoneNumber,
                          String firstName, String lastName) {
            super(customerId, username, password, phoneNumber);
            this.firstName = firstName;
            this.lastName = lastName;
        }

        public String getFirstName() { return firstName; }
        public String getLastName() { return lastName; }
    }

    public static class Company extends Customer {
        private String companyName;
        private int registrationNo;

        public Company(int customerId, String username, String password, int phoneNumber,
                       String companyName, int registrationNo) {
            super(customerId, username, password, phoneNumber);
            this.companyName = companyName;
            this.registrationNo = registrationNo;
        }

        public String getCompanyName() { return companyName; }
        public int getRegistrationNo() { return registrationNo; }
    }
}
