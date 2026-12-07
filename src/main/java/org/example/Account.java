package org.example;

public class Account {
    private double balance;
    private String status; // "Verified", "Suspended", "Closed"

    public Account(double initialBalance, String initialStatus) {
        this.balance = initialBalance;
        this.status = initialStatus;
    }

    public boolean deposit(double amount) {
        if (status.equals("Closed") || amount <= 0) return false;   // D1
        balance += amount;
        return true;
    }

    public boolean withdraw(double amount) {
        if (status.equals("Closed") || status.equals("Suspended")) return false; // D2
        if (amount > balance) return false;                                       // D3
        balance -= amount;
        return true;
    }

    public double getBalance() { return balance; }
    public String getStatus() { return status; }   // added for Section E (credit score check needs the status)
    public void setStatus(String status) { this.status = status; }
}