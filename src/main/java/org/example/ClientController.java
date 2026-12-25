package org.example;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller class coordinating user actions (GUI requests) with services.
 */
public class ClientController {
    private AccountService accountService;
    private double dailyTransferLimit = 1000.0; // Defined limit rule
    private final Map<String, Double> sentToday = new HashMap<>(); // key: account + date

    public ClientController(AccountService accountService) {
        this.accountService = accountService;
    }

    public String handleDeposit(String accountNumber, double amount) {
        if (accountService.findAccount(accountNumber) == null) return "Deposit failed: Account not found"; // NEW
        boolean success = accountService.processDeposit(accountNumber, amount);
        if (success) {
            return "Deposit successful";
        } else {
            return "Deposit failed: Invalid amount or account closed, suspended or unverified";
        }
    }

    public String handleWithdrawal(String accountNumber, double amount) {
        Account account = accountService.findAccount(accountNumber);
        if (account == null) {
            return "Withdrawal failed: Account not found";
        }
        if (isCreditDenied(account, amount, account.getBalance())) {
            return TransactionProcessor.CREDIT_DENIED;
        }
        boolean success = accountService.processWithdrawal(accountNumber, amount);
        if (success) {
            return "Withdrawal successful";
        } else {
            return "Withdrawal failed: Insufficient funds, closed/suspended/unverified account, or invalid amount";
        }
    }

    public String handleTransfer(String sourceAccNo, String targetAccNo, double amount) {
        Account source = accountService.findAccount(sourceAccNo);
        Account target = accountService.findAccount(targetAccNo);

        if (source == null || target == null) {
            return "Transfer failed: Account not found";
        }

        String key = sourceAccNo + ":" + LocalDate.now();
        double sent = sentToday.getOrDefault(key, 0.0);
        double remaining = Math.round((dailyTransferLimit - sent) * 100) / 100.0;

        if (isCreditDenied(source, amount, Math.min(source.getBalance(), remaining))) {
            return TransactionProcessor.CREDIT_DENIED;
        }

        boolean success = source.transfer(target, amount, remaining);
        if (success) {
            sentToday.put(key, sent + amount);
            return "Transfer successful";
        } else {
            return "Transfer failed: Check status, balance, or transfer limit ($" + dailyTransferLimit + ")";
        }
    }

    /** Simulates a loan request's credit decision without disbursing funds. */
    public String handleLoanCreditCheck(String accountNumber, double amount) {
        Account account = accountService.findAccount(accountNumber);
        if (account == null) {
            return "Loan credit check failed: Account not found";
        }
        String status = account.getStatus();
        if (!"Verified".equals(status)) {
            return "Loan credit check failed: Account is not verified";
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            return "Loan credit check failed: Invalid amount";
        }
        if (!CreditScoreChecker.isAllowed(account.getCreditScore(), amount, status)) {
            return TransactionProcessor.CREDIT_DENIED;
        }
        return "Loan credit check passed";
    }

    private static boolean isCreditDenied(Account account, double amount, double amountLimit) {
        String status = account.getStatus();
        return "Verified".equals(status)
                && !CreditScoreChecker.isAllowed(account.getCreditScore(), amount, status)
                && Double.isFinite(amount) && amount > 0 && amount <= amountLimit;
    }
}