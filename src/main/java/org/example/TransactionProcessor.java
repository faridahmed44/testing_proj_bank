package org.example;


public class TransactionProcessor {

    public boolean transfer(Account from, Account to, double amount) {
        if (from == null || to == null) return false;

        if (amount <= 0) return false;

        if (!from.withdraw(amount)) return false;

        if (!to.deposit(amount)) {
            from.deposit(amount);
            return false;
        }

        return true;
    }
}