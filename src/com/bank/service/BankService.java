package com.bank.service;

import com.bank.exception.AccountNotFoundException;
import com.bank.exception.InsufficientBalanceException;
import com.bank.exception.InvalidAmountException;
import com.bank.exception.InvalidNameException;
import com.bank.model.Account;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class BankService {
    private final Map<String, Account> accounts = new ConcurrentHashMap<>();
    private final Random random = new Random();


    public Account createAccount(String name) throws InvalidNameException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidNameException("Account holder name cannot be empty.");
        }

        String accountNumber = generateAccountNumber(name);
        Account newAccount = new Account(accountNumber, name.trim());
        accounts.put(accountNumber, newAccount);
        return newAccount;
    }


    private String generateAccountNumber(String name) {
        String initials = Arrays.stream(name.split("\\s+"))
                .filter(s -> !s.isEmpty())
                .map(s -> String.valueOf(s.charAt(0)))
                .collect(Collectors.joining())
                .toUpperCase();

        String uniqueAccountNumber;
        do {
            int randomNumber = 1000 + random.nextInt(9000);
            uniqueAccountNumber = initials + randomNumber;
        } while (accounts.containsKey(uniqueAccountNumber));

        return uniqueAccountNumber;
    }


    public Account getAccount(String accountNumber) throws AccountNotFoundException {
        Account account = accounts.get(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException("Account not found: " + accountNumber);
        }
        return account;
    }

    public void transfer(String fromAccountNum, String toAccountNum, double amount)
            throws AccountNotFoundException, InsufficientBalanceException, InvalidAmountException {

        if (amount <= 0) {
            throw new InvalidAmountException("Transfer amount must be positive.");
        }
        if (fromAccountNum.equals(toAccountNum)) {
            throw new InvalidAmountException("Cannot transfer funds to the same account.");
        }

        Account fromAcc = getAccount(fromAccountNum);
        Account toAcc = getAccount(toAccountNum);

        if(amount>fromAcc.getBalance()){
            throw new InsufficientBalanceException("Insufficient funds.");
        }

        Object lock1 = fromAccountNum.compareTo(toAccountNum) < 0 ? fromAcc : toAcc;
        Object lock2 = fromAccountNum.compareTo(toAccountNum) < 0 ? toAcc : fromAcc;

        synchronized (lock1) {
            synchronized (lock2) {
                fromAcc.performWithdrawal(amount);
                toAcc.performDeposit(amount);
            }
        }
    }

    public List<Account> findAccountsByName(String name) {
        return accounts.values().stream()
                .filter(acc -> acc.getAccountHolderName().equalsIgnoreCase(name))
                .collect(Collectors.toList());
    }
}
