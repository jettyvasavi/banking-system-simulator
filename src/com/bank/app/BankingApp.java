package com.bank.app;

import com.bank.exception.AccountNotFoundException;
import com.bank.exception.InsufficientBalanceException;
import com.bank.exception.InvalidAmountException;
import com.bank.exception.InvalidNameException;
import com.bank.model.Account;
import com.bank.service.BankService;

import java.util.InputMismatchException;
import java.util.Scanner;

public class BankingApp {
    private static final BankService bankService = new BankService();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("Welcome to the Banking System Simulator");
        while (true) {
            showMainMenu();
            try {
                int choice = scanner.nextInt();
                scanner.nextLine();

                switch (choice) {
                    case 1:
                        handleCreateAccount();
                        break;
                    case 2:
                        handleAccountOperations();
                        break;
                    case 3:
                        handleMultithreadingDemo();
                        break;
                    case 4:
                        System.out.println("Thank you for using the Banking System. Goodbye!");
                        return;
                    default:
                        System.err.println("Invalid choice. Please enter a number between 1 and 4.");
                }
            } catch (InputMismatchException e) {
                System.err.println("Invalid input. Please enter a number.");
                scanner.nextLine();
            }
        }
    }

    private static void showMainMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1. Create a new account");
        System.out.println("2. Perform operations on existing account");
        System.out.println("3. Run concurrent operations demo (Multithreading)");
        System.out.println("4. Exit");
        System.out.print("Enter your choice: ");
    }

    private static void handleCreateAccount() {
        System.out.print("Enter your full name: ");
        String name = scanner.nextLine();
        try {
            Account newAccount = bankService.createAccount(name);
            System.out.println("Account created successfully!");
            System.out.println("Your new Account Number is: " + newAccount.getAccountNumber());
            System.out.println(newAccount);
        } catch (InvalidNameException e) {
            System.err.println("Account creation failed: " + e.getMessage());
        }
    }

    private static void handleAccountOperations() {
        System.out.print("Enter your account number: ");
        String accNum = scanner.nextLine();
        try {
            Account account = bankService.getAccount(accNum);
            System.out.println("Welcome, " + account.getAccountHolderName() + "!");
            showAccountMenu(account);
        } catch (AccountNotFoundException e) {
            System.err.println(e.getMessage());
        }
    }

    private static void showAccountMenu(Account account) {
        while (true) {
            System.out.println("\n--- Account Menu for " + account.getAccountNumber() + " ---");
            System.out.println("1. Deposit");
            System.out.println("2. Withdraw");
            System.out.println("3. Transfer");
            System.out.println("4. Show Balance");
            System.out.println("5. Return to Main Menu");
            System.out.print("Enter your choice: ");

            try {
                int choice = scanner.nextInt();
                scanner.nextLine();

                switch (choice) {
                    case 1:
                        handleDeposit(account);
                        break;
                    case 2:
                        handleWithdraw(account);
                        break;
                    case 3:
                        handleTransfer(account);
                        break;
                    case 4:
                        handleShowBalance(account);
                        break;
                    case 5:
                        return;
                    default:
                        System.err.println("Invalid choice. Please enter a number between 1 and 5.");
                }
            } catch (InputMismatchException e) {
                System.err.println("Invalid input. Please enter a number.");
                scanner.nextLine();
            }
        }
    }

    private static void handleDeposit(Account account) {
        try {
            System.out.print("Enter amount to deposit: ");
            double amount = scanner.nextDouble();
            account.deposit(amount);
            System.out.println("Deposit successful.");
            System.out.println(account);
        } catch (InputMismatchException e) {
            System.err.println("Invalid amount. Please enter a number.");
            scanner.nextLine();
        } catch (InvalidAmountException e) {
            System.err.println("Deposit failed: " + e.getMessage());
        }
    }

    private static void handleWithdraw(Account account) {
        try {
            System.out.print("Enter amount to withdraw: ");
            double amount = scanner.nextDouble();
            scanner.nextLine();

            account.withdraw(amount);
            System.out.println("Withdrawal successful.");

        } catch (InputMismatchException e) {
            System.err.println("Invalid amount. Please enter a number.");
            scanner.nextLine();
        } catch (InvalidAmountException | InsufficientBalanceException e) {
            System.err.println("Withdrawal failed: " + e.getMessage());
        } finally {
            System.out.println("--- Current Status ---");
            System.out.println(account);
        }
    }

    private static void handleTransfer(Account fromAccount) {
        try {
            System.out.print("Enter destination account number: ");
            String toAccNum = scanner.nextLine();
            System.out.print("Enter amount to transfer: ");
            double amount = scanner.nextDouble();
            scanner.nextLine();

            bankService.transfer(fromAccount.getAccountNumber(), toAccNum, amount);
            System.out.println("Transfer successful!");
            System.out.println("Your new balance: " + fromAccount.getBalance());

        } catch (InputMismatchException e) {
            System.err.println("Invalid amount. Please enter a number.");
            scanner.nextLine();
        } catch (AccountNotFoundException | InvalidAmountException | InsufficientBalanceException e) {
            System.err.println("Transfer failed: " + e.getMessage());
        }
    }

    private static void handleShowBalance(Account account) {
        System.out.println(account);
    }

    private static void handleMultithreadingDemo() {
        System.out.println("\n--- Multithreading Demo ---");
        System.out.print("Enter account number to stress test: ");
        String accNum = scanner.nextLine();
        try {
            Account account = bankService.getAccount(accNum);
            System.out.println("Starting balance: " + account.getBalance());
            System.out.println("Simulating 1000 deposits of 10 and 1000 withdrawals of 5 concurrently...");

            Thread depositThread = new Thread(() -> {
                for (int i = 0; i < 1000; i++) {
                    try {
                        account.deposit(10);
                    } catch (InvalidAmountException e) {  }
                }
            });

            Thread withdrawThread = new Thread(() -> {
                for (int i = 0; i < 1000; i++) {
                    try {
                        account.withdraw(5);
                    } catch (Exception e) {  }
                }
            });

            depositThread.start();
            withdrawThread.start();

            try {
                depositThread.join();
                withdrawThread.join();
            } catch (InterruptedException e) {
                System.err.println("Simulation was interrupted.");
            }

            System.out.println("--- Simulation Complete ---");
            System.out.println("Final balance: " + account.getBalance());
            System.out.println("(Expected: Initial Balance + 5000.0)");
            System.out.println("If final balance matches expected, synchronization was successful.");

        } catch (AccountNotFoundException e) {
            System.err.println(e.getMessage());
        }
    }
}
