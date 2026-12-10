package org.example;

import java.util.function.Function;

public class ClientController {
    private final Function<String, Account> findAccount;

    public ClientController(Function<String, Account> findAccount) {
        this.findAccount = findAccount;
    }

    public String handleDeposit(String accountNumber, double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            return "Please enter a valid amount";
        }
        Account account = findAccount.apply(accountNumber);
        if (account == null) {
            return "Deposit failed: Account not found";
        }
        return account.deposit(amount) ? "Deposit successful" : "Deposit failed: Account is not Verified";
    }
}
