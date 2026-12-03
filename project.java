
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// ================= USER CLASS =================

class User {
    private String name;

    public User(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}

// ================= TRANSACTION CLASS =================

class Transaction {
    private String description;
    private double amount;
    private LocalDateTime dateTime;

    public Transaction(String description, double amount) {
        this.description = description;
        this.amount = amount;
        this.dateTime = LocalDateTime.now();
    }

    public void display() {
        DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        System.out.println(
            description + " | Rs. " + amount +
            " | " + dateTime.format(formatter)
        );
    }
}

// ================= ABSTRACT BANK ACCOUNT =================

abstract class BankAccount {
    private String accountNumber;
    private String pin;
    private User user;
    protected double balance;

    private ArrayList<Transaction> transactions =
        new ArrayList<>();

    public BankAccount(String accountNumber, String pin,
                       User user, double balance) {
        this.accountNumber = accountNumber;
        this.pin = pin;
        this.user = user;
        this.balance = balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getAccountHolder() {
        return user.getName();
    }

    public double getBalance() {
        return balance;
    }

    public boolean verifyPin(String enteredPin) {
        return pin.equals(enteredPin);
    }

    protected void addTransaction(String description,
                                  double amount) {
        transactions.add(new Transaction(description, amount));
    }

    public void deposit(double amount) {
        balance += amount;
        addTransaction("Money Deposited", amount);
    }

    public abstract boolean canWithdraw(double amount);

    public boolean withdraw(double amount) {
        if (amount <= 0 || !canWithdraw(amount)) {
            return false;
        }

        balance -= amount;
        addTransaction("Money Withdrawn", amount);
        return true;
    }

    public void showTransactions() {
        if (transactions.isEmpty()) {
            System.out.println("No Transactions Found!");
            return;
        }

        System.out.println("\n===== TRANSACTION HISTORY =====");

        for (Transaction transaction : transactions) {
            transaction.display();
        }
    }
}

// ================= SAVINGS ACCOUNT =================

class SavingsAccount extends BankAccount {

    public SavingsAccount(String accountNumber, String pin,
                          User user, double balance) {
        super(accountNumber, pin, user, balance);
    }

    @Override
    public boolean canWithdraw(double amount) {
        return amount > 0 && amount <= balance;
    }
}

// ================= CURRENT ACCOUNT =================

class CurrentAccount extends BankAccount {

    private final double overdraftLimit = 5000;

    public CurrentAccount(String accountNumber, String pin,
                          User user, double balance) {
        super(accountNumber, pin, user, balance);
    }

    @Override
    public boolean canWithdraw(double amount) {
        return amount > 0 &&
               amount <= balance + overdraftLimit;
    }
}

// ================= ATM CLASS =================

class ATM {

    private HashMap<String, BankAccount> accounts =
        new HashMap<>();

    private Scanner sc = new Scanner(System.in);

    // Add Account
    public void addAccount(BankAccount account) {
        if (accounts.containsKey(account.getAccountNumber())) {
            throw new IllegalArgumentException(
                "Duplicate Account Number!"
            );
        }

        accounts.put(account.getAccountNumber(), account);
    }

    // Read Integer Safely
    private int readInt(String message) {
        while (true) {
            System.out.print(message);

            try {
                return Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please Enter a Valid Number!");
            }
        }
    }

    // Read Amount Safely
    private double readAmount(String message) {
        while (true) {
            System.out.print(message);

            try {
                double amount = Double.parseDouble(sc.nextLine());

                if (amount <= 0) {
                    System.out.println(
                        "Amount Must Be Greater Than Zero!"
                    );
                    continue;
                }

                return amount;

            } catch (NumberFormatException e) {
                System.out.println("Invalid Amount!");
            }
        }
    }

    // PIN Login
    public BankAccount login() {

        System.out.println("\nATM Card Inserted Successfully!");
        System.out.println("Please Enter Your ATM PIN.");

        System.out.print("Enter ATM PIN: ");
        String enteredPin = sc.nextLine();

        for (BankAccount account : accounts.values()) {

            if (account.verifyPin(enteredPin)) {
                System.out.println("\nLogin Successful!");
                System.out.println(
                    "Welcome " + account.getAccountHolder()
                );

                return account;
            }
        }

        System.out.println("\nInvalid ATM PIN!");
        return null;
    }

    // Check Balance
    private void checkBalance(BankAccount account) {
        System.out.println(
            "\nAvailable Balance: Rs. " + account.getBalance()
        );
    }

    // Deposit Money
    private void depositMoney(BankAccount account) {

        double amount =
            readAmount("Enter Deposit Amount: Rs. ");

        account.deposit(amount);

        System.out.println("Money Deposited Successfully!");
    }

    // Withdraw Money
    private void withdrawMoney(BankAccount account) {

        double amount =
            readAmount("Enter Withdrawal Amount: Rs. ");

        if (account.withdraw(amount)) {
            System.out.println("Please Collect Your Cash!");
        } else {
            System.out.println("Insufficient Balance!");
        }
    }

    // Transaction History
    private void transactionHistory(BankAccount account) {
        account.showTransactions();
    }

    // ATM Menu
    private void showMenu(BankAccount account) {

        int choice;

        do {
            System.out.println("\n========== ATM MENU ==========");
            System.out.println("1. Check Balance");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Transaction History");
            System.out.println("5. Logout");
            System.out.println("==============================");

            choice = readInt("Enter Your Choice: ");

            switch (choice) {

                case 1:
                    checkBalance(account);
                    break;

                case 2:
                    depositMoney(account);
                    break;

                case 3:
                    withdrawMoney(account);
                    break;

                case 4:
                    transactionHistory(account);
                    break;

                case 5:
                    System.out.println(
                        "\nThank You For Using Our ATM!"
                    );
                    System.out.println("Please Take Your Card.");
                    break;

                default:
                    System.out.println("Invalid Choice!");
            }

        } while (choice != 5);
    }

    // Start ATM
    public void start() {

        System.out.println("================================");
        System.out.println("       WELCOME TO JAVA ATM");
        System.out.println("================================");

        while (true) {

            BankAccount account = login();

            if (account != null) {
                showMenu(account);
            }

            System.out.print(
                "\nDo You Want To Use ATM Again? (yes/no): "
            );

            String answer = sc.nextLine();

            if (!answer.equalsIgnoreCase("yes")) {
                System.out.println("\nATM Session Ended.");
                break;
            }
        }

        sc.close();
    }
}

// ================= MAIN CLASS =================

public class Main {

    public static void main(String[] args) {

        ATM atm = new ATM();

        // Demo Accounts

        atm.addAccount(
            new SavingsAccount(
                "1001001",
                "1234",
                new User("Prashant"),
                10000
            )
        );

        atm.addAccount(
            new CurrentAccount(
                "1001002",
                "5678",
                new User("Rahul"),
                25000
            )
        );

        atm.addAccount(
            new SavingsAccount(
                "1001003",
                "4321",
                new User("Aman"),
                15000
            )
        );

        atm.start();
    }
}
