package com.mybank;

import com.mybank.config.DatabaseConfig;
import com.mybank.entities.*;
import com.mybank.service.AccountService;
import com.mybank.service.TransactionService;
import com.mybank.service.UserService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class MainApp {
    private static Scanner scanner = new Scanner(System.in);
    private static Long currentUserId = null;
    private static String accountHolderName = null;

    public static void main(String[] args) {
        showWelcomeScreen();
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
        context.register(DatabaseConfig.class);
        context.refresh();

        System.out.println("NAB Application Started");

        while (currentUserId == null) {
            showAuthMenu();
            int choice = getIntInput("Enter your choice: ");

            switch (choice) {
                case 1 -> currentUserId = signUp(context);
                case 2 -> currentUserId = signIn(context);
                case 3 -> {
                    context.close();
                    System.exit(0);
                }
                default -> System.out.println("Invalid choice!");
            }
        }
        showBankingMenu(context);
        context.close();
    }

    private static void showWelcomeScreen() {
        System.out.println("<<WELCOME TO NAB>>");
    }

    private static void showAuthMenu() {
        System.out.println("\nPlease choose an option:");
        System.out.println("1. Sign Up (New User)");
        System.out.println("2. Sign In (Existing User)");
        System.out.println("3. Exit");
    }

    private static void showBankingMenu(AnnotationConfigApplicationContext context) {
        AccountService accountService = context.getBean(AccountService.class);
        UserService userService = context.getBean(UserService.class);
        TransactionService transactionService = context.getBean(TransactionService.class);
        while (true) {
            System.out.println("\nNAB Banking Menu:");
            System.out.println("1.  Create Account ");
            System.out.println("2.  Find My Accounts");
            System.out.println("3.  Check Balance");
            System.out.println("4.  Deposit");
            System.out.println("5.  Withdraw");
            System.out.println("6.  Transfer Funds");
            System.out.println("7.  View Transactions");
            System.out.println("8.  Logout");

            int choice = getIntInput("Enter your choice: ");

            try {
                switch (choice) {
                    case 1 -> createAccount(accountService);
                    case 2 -> findMyAccounts(accountService, currentUserId, accountHolderName);
                    case 3 -> checkBalance(accountService);
                    case 4 -> deposit(accountService);
                    case 5 -> withdraw(accountService);
                    case 6 -> transfer(accountService);
                    case 7 -> viewTransactions(transactionService);
                    case 8 -> {
                        System.out.println("Logged out successfully");
                        currentUserId = null;
                        accountHolderName = null;
                        return;
                    }
                    default -> System.out.println("Invalid choice");
                }
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
    }

    private static Long signUp(AnnotationConfigApplicationContext context) {
        UserService userService = context.getBean(UserService.class);
        System.out.print("Enter new username: ");
        String username = scanner.nextLine();
        System.out.print("Enter your full name (account holder): ");
        accountHolderName = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        try {
            User user = new User(username, password);
            userService.createUser(user);
            System.out.println("Sign up successful.. ");
            System.out.println("Please sign in to continue.");
            return null;
        } catch (Exception e) {
            System.out.println("Sign up failed: " + e.getMessage());
            return null;
        }
    }

    private static Long signIn(AnnotationConfigApplicationContext context) {
        UserService userService = context.getBean(UserService.class);
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter your full name (account Holder): ");
        accountHolderName = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        try {
            User user = userService.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            if (user.getPassword().equals(password)) {
                System.out.println("Welcome back" + accountHolderName);
                return user.getId();
            } else {
                System.out.println("Invalid password!");
                accountHolderName = null;
                return null;
            }
        } catch (Exception e) {
            System.out.println("Sign in failed: " + e.getMessage());
            accountHolderName = null;
            return null;
        }
    }

    private static void createAccount(AccountService accountService) {
        System.out.println("\nCreating account");
        System.out.print("Enter initial balance: Rs.");
        BigDecimal balance = getBigDecimalInput();
        Account account = new Account(accountHolderName, balance);
        account.setUserId(currentUserId);
        Account savedAccount = accountService.createAccount(account);
        System.out.println("\n ACCOUNT CREATED SUCCESSFULLY");
        System.out.println(" YOUR ACCOUNT ID: " + savedAccount.getAccountId());
        System.out.println(" Account Holder: " + savedAccount.getAccountHolderName());
        System.out.println(" Initial Balance: Rs." + savedAccount.getBalance());
    }

    private static void findMyAccounts(AccountService accountService, Long userId, String accountHolderName) {
        System.out.println("\nSearching accounts");

        List<Account> accounts = accountService.findMyAccounts(userId);

        if (accounts.isEmpty()) {
            System.out.println("No accounts found for " + accountHolderName);
            System.out.println("Create your first account using option 1!");
        } else {
            System.out.println("\nYOUR ACCOUNTS (" + accountHolderName + "):");
            System.out.println("═══════════════════════════════════════");
            for (Account acc : accounts) {
                System.out.println("Account ID: " + acc.getAccountId());
                System.out.println("Balance: Rs." + acc.getBalance());
            }
        }
    }


    private static void checkBalance(AccountService accountService) {
        System.out.print("\nEnter account ID: ");
        Long accountId = getLongInput();
        accountService.checkBalance(accountId);
    }

    private static void deposit(AccountService accountService) {
        System.out.print("\nEnter account ID: ");
        Long accountId = getLongInput();
        System.out.print("Enter deposit amount: ₹");
        BigDecimal amount = getBigDecimalInput();
        accountService.deposit(accountId, amount);
        System.out.println("Deposit completed successfully!");
    }

    private static void withdraw(AccountService accountService) {
        System.out.print("\nEnter account ID: ");
        Long accountId = getLongInput();
        System.out.print("Enter withdraw amount: ₹");
        BigDecimal amount = getBigDecimalInput();
        accountService.withdraw(accountId, amount);
        System.out.println("Withdrawal completed successfully!");
    }

    private static void transfer(AccountService accountService) {
        System.out.print("\nEnter FROM account ID: ");
        Long fromId = getLongInput();
        System.out.print("Enter TO account ID: ");
        Long toId = getLongInput();
        System.out.print("Enter transfer amount: ₹");
        BigDecimal amount = getBigDecimalInput();
        accountService.transfer(fromId, toId, amount);
        System.out.println("Transfer completed successfully!");
    }

    private static void viewTransactions(TransactionService transactionService) {
        System.out.print("\nEnter account ID: ");
        Long accountId = getLongInput();
        transactionService.getTransactions(accountId);
    }

    private static Long getLongInput() {
        while (true) {
            try {
                String input = scanner.nextLine();
                return Long.parseLong(input);
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }

    private static BigDecimal getBigDecimalInput() {
        while (true) {
            try {
                String input = scanner.nextLine();
                BigDecimal amount = new BigDecimal(input);
                if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.print("Amount must be positive: Rs.");
                    continue;
                }
                return amount;
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid amount: Rs.");
            }
        }
    }

    private static int getIntInput(String input) {
        while (true) {
            try {
                System.out.print(input);
                return Integer.parseInt(scanner.nextLine());
            }
            catch (NumberFormatException e) {
                System.out.println("Please enter a valid number");
            }
        }
    }
}
