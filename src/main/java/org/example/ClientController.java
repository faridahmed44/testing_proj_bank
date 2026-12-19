package org.example;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class ClientController {
    private static final BigDecimal DAILY_LIMIT = BigDecimal.valueOf(1000.0);
    private static final String TRANSFER_FAILED =
            "Transfer failed: Check status, balance, or transfer limit ($1,000.00)";

    private final AccountService accountService;
    private final Clock clock;
    private final Map<String, BigDecimal> dailyTransfers = new HashMap<>();
    private LocalDate transferDate;

    public ClientController(AccountService accountService) {
        this(accountService, Clock.systemDefaultZone());
    }

    ClientController(AccountService accountService, Clock clock) {
        this.accountService = accountService;
        this.clock = clock;
        transferDate = LocalDate.now(clock);
    }

    public String handleDeposit(String accountNumber, double amount) {
        if (!Double.isFinite(amount)) return "Please enter a valid amount";
        if (amount <= 0) return "Amount must be greater than 0";
        if (accountService.processDeposit(accountNumber, amount)) {
            return "Deposit successful";
        }
        if (accountService.findAccount(accountNumber) == null) {
            return "Deposit failed: Account not found";
        }
        return "Deposit failed: Account is not Verified";
    }

    public String handleWithdrawal(String accountNumber, double amount) {
        if (!Double.isFinite(amount)) return "Please enter a valid amount";
        if (amount <= 0) return "Amount must be greater than 0";
        if (accountService.processWithdrawal(accountNumber, amount)) {
            return "Withdrawal successful";
        }
        Account account = accountService.findAccount(accountNumber);
        if (account == null) return "Withdrawal failed: Account not found";
        if (!"Verified".equals(account.getStatus())) {
            return "Withdrawal failed: Account is not Verified";
        }
        return "Insufficient funds";
    }

    public String handleTransfer(String sourceNumber, String targetNumber, double amount) {
        Account source = accountService.findAccount(sourceNumber);
        Account target = accountService.findAccount(targetNumber);
        if (source == null || target == null) return "Transfer failed: Account not found";
        if (!Double.isFinite(amount) || amount <= 0) return TRANSFER_FAILED;

        LocalDate today = LocalDate.now(clock);
        if (!today.equals(transferDate)) {
            dailyTransfers.clear();
            transferDate = today;
        }
        // Ne7seb el limit ely fadl lel account el nharda.
        BigDecimal sent = dailyTransfers.getOrDefault(sourceNumber, BigDecimal.ZERO);
        BigDecimal remaining = DAILY_LIMIT.subtract(sent);
        BigDecimal requested = BigDecimal.valueOf(amount);
        if (requested.compareTo(remaining) > 0
                || !source.transfer(target, amount, remaining.doubleValue())) {
            return TRANSFER_FAILED;
        }
        dailyTransfers.put(sourceNumber, sent.add(requested));
        return "Transfer successful";
    }

    public Double getBalance(String accountNumber) {
        Account account = accountService.findAccount(accountNumber);
        return account == null ? null : account.getBalance();
    }
}
