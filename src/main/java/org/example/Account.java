package org.example;

public class Account {
    private double balance;
    private String status; // "Verified", "Suspended", "Closed"

    public Account(double initialBalance, String initialStatus) {
        this.balance = initialBalance;
        this.status = initialStatus;
    }

    public boolean deposit(double amount) {
        // D1 - Suspended is "View only" per the state table, so deposits are blocked too (bug fix BL-03)
        if (status.equals("Closed") || status.equals("Suspended") || amount <= 0) return false;
        balance += amount;
        return true;
    }

    public boolean withdraw(double amount) {
        if (status.equals("Closed") || status.equals("Suspended")) return false; // D2
        if (amount <= 0) return false;                                            // D4 - bug fix BL-01: reject zero/negative
        if (amount > balance) return false;                                       // D3
        balance -= amount;
        return true;
    }

    public double getBalance() { return balance; }
    public void setStatus(String status) { this.status = status; }
}