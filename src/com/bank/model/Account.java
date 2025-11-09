package com.bank.model;

import com.bank.exception.InsufficientBalanceException;
import com.bank.exception.InvalidAmountException;

public class Account {
    private final String accountNumber;
    private final String accountHolderName;
    private double balance;

    public Account(String accountNumber, String accountHolderName) {
        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.balance = 0.0;
    }


    public String getAccountNumber() {
        return accountNumber;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public double getBalance() {
        return balance;
    }


    public synchronized void deposit(double amount) throws InvalidAmountException {
        performDeposit(amount);
    }


    public synchronized void withdraw(double amount) throws InvalidAmountException, InsufficientBalanceException {
        performWithdrawal(amount);
    }


    public void performDeposit(double amount) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Deposit amount must be positive.");
        }
        this.balance += amount;
    }

    public void performWithdrawal(double amount) throws InvalidAmountException, InsufficientBalanceException {
        if (amount <= 0) {
            throw new InvalidAmountException("Withdrawal amount must be positive.");
        }
        if (amount > this.balance) {
            throw new InsufficientBalanceException("Insufficient funds. Available balance: " + this.balance);
        }
        this.balance -= amount;
    }

    @Override
    public String toString() {
        return "Account [Number=" + accountNumber +
                ", Holder=" + accountHolderName +
                ", Balance=" + String.format("%.2f", balance) + "]";
    }
}
