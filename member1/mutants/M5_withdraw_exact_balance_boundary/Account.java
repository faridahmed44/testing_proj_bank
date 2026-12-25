package org.example;

public class Account {
    private String accountNumber;
    private double balance;
    private String status; // "Unverified", "Verified", "Suspended", "Closed"

    private int creditScore = 700;  // NEW

    public Account(String accountNumber, double initialBalance, String initialStatus) {
        this.accountNumber = accountNumber;
        this.balance = initialBalance;
        this.status = initialStatus;
    }

    public boolean deposit(double amount) {
        if (!status.equals("Verified") || !Double.isFinite(amount) || amount <= 0) {   // D1
            return false;
        }
        balance += amount;
        return true;
    }

    public boolean withdraw(double amount) {
        if (!status.equals("Verified") || !Double.isFinite(amount) || amount <= 0) {   // D2
            return false;
        }
        if (amount >= balance) {                                                        // D3
            return false;
        }
        balance -= amount;
        return true;
    }

    public boolean transfer(Account targetAccount, double amount, double transferLimit) {
        if (!status.equals("Verified")) {                                              // D4
            return false;
        }
        if (!Double.isFinite(amount) || amount <= 0 || amount > transferLimit || amount > balance) { // D5
            return false;
        }
        if (targetAccount == null || targetAccount == this) {                          // D6
            return false;
        }
        if (!targetAccount.deposit(amount)) {   // D7: target must accept before money leaves
            return false;
        }
        this.balance -= amount;
        return true;
    }

    public void updateStatus(String trigger) {
        switch (trigger) {
            case "Verify":
            case "AdminVerify":
                if (this.status.equals("Unverified")) this.status = "Verified";
                break;
            case "AdminReject":
                if (this.status.equals("Unverified")) this.status = "Closed";
                break;
            case "Violation":
                if (this.status.equals("Verified")) this.status = "Suspended";
                break;
            case "AdminClose":
                if (this.status.equals("Verified") || this.status.equals("Suspended")) this.status = "Closed";
                break;
            case "AdminAction":
                this.status = "Closed";
                break;
            case "Appeal":
                if (this.status.equals("Suspended")) this.status = "Verified";
                break;
            default:
                // No change for invalid triggers
                break;
        }
    }

    public double getBalance() {
        return balance;
    }

    public String getStatus() {
        return status;
    }

    public int getCreditScore() {  // NEW
        return creditScore;  // NEW
    }

    public void setCreditScore(int creditScore) {  // NEW
        this.creditScore = creditScore;  // NEW
    }

    public void setStatus(String status) {
        if (this.status.equals("Closed")) return;   // Closed is terminal  // NEW
        this.status = status;
    }

    public String getAccountNumber() {
        return accountNumber;
    }
}