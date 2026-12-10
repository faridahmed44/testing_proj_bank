package org.example;

public class Account {
    private double balance;
    private String status;

    public Account(double initialBalance, String initialStatus) {
        this.balance = initialBalance;
        this.status = initialStatus;
    }

    public boolean deposit(double amount) {
        // D1 - Suspended is "View only" per the state table, so deposits are blocked too (bug fix BL-03)
        if (!allowsTransactions() || !Double.isFinite(amount) || amount <= 0) return false;
        balance += amount;
        return true;
    }

    public boolean withdraw(double amount) {
        if (!allowsTransactions()) return false; // D2
        if (!Double.isFinite(amount) || amount <= 0) return false;                 // D4
        if (amount > balance) return false;                                       // D3
        balance -= amount;
        return true;
    }

    public boolean allowsTransactions() {
        return "Verified".equals(status);
    }

    public boolean updateStatus(String trigger) {
        if ((("Verify".equals(trigger) || "AdminVerify".equals(trigger)) && "Unverified".equals(status))
                || ("Appeal".equals(trigger) && "Suspended".equals(status))) {
            status = "Verified";
            return true;
        }
        if ("Violation".equals(trigger) && "Verified".equals(status)) {
            status = "Suspended";
            return true;
        }
        if ((("AdminReject".equals(trigger) || "AdminAction".equals(trigger)) && "Unverified".equals(status))
                || (("AdminClose".equals(trigger) || "AdminAction".equals(trigger))
                    && ("Verified".equals(status) || "Suspended".equals(status)))) {
            status = "Closed";
            return true;
        }
        return false;
    }

    public String getStatus() { return status; }
    public double getBalance() { return balance; }
}
