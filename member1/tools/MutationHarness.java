package org.example;

// Small dependency-free runner for the seven assigned mutation test cases.
// It runs against the original Account.java or one mutant Account.java.
public class MutationHarness {
    private static final double DELTA = 0.001;

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void balance(double expected, Account account, String message) {
        if (Math.abs(expected - account.getBalance()) > DELTA) {
            throw new AssertionError(message + " (expected " + expected
                    + ", actual " + account.getBalance() + ")");
        }
    }

    private static void TC1() {
        Account a = new Account("300000001", 500.00, "Verified");
        check(a.deposit(200.00), "TC1: valid deposit should succeed");
        balance(700.00, a, "TC1: deposit should increase balance");
    }

    private static void TC2() {
        Account a = new Account("300000002", 500.00, "Verified");
        check(!a.deposit(0.00), "TC2: zero deposit should fail");
        balance(500.00, a, "TC2: balance after zero deposit");
        check(!a.deposit(-50.00), "TC2: negative deposit should fail");
        balance(500.00, a, "TC2: balance after negative deposit");
    }

    private static void TC3() {
        Account a = new Account("300000003", 500.00, "Closed");
        check(!a.deposit(100.00), "TC3: Closed account deposit should fail");
        balance(500.00, a, "TC3: balance must not change");
    }

    private static void TC4() {
        Account a = new Account("300000004", 500.00, "Verified");
        check(a.withdraw(200.00), "TC4: valid withdrawal should succeed");
        balance(300.00, a, "TC4: withdrawal should reduce balance");
    }

    private static void TC5() {
        Account a = new Account("300000005", 500.00, "Verified");
        check(a.withdraw(500.00), "TC5: withdrawal equal to balance should succeed");
        balance(0.00, a, "TC5: full withdrawal should leave zero");
    }

    private static void TC6() {
        Account a = new Account("300000006", 500.00, "Verified");
        check(!a.withdraw(500.01), "TC6: overdraft should fail");
        balance(500.00, a, "TC6: balance after overdraft");
        check(!a.withdraw(0.00), "TC6: zero withdrawal should fail");
        balance(500.00, a, "TC6: balance after zero withdrawal");
        check(!a.withdraw(-50.00), "TC6: negative withdrawal should fail");
        balance(500.00, a, "TC6: balance after negative withdrawal");
    }

    private static void TC7() {
        Account suspended = new Account("300000007", 500.00, "Suspended");
        Account closed = new Account("300000008", 500.00, "Closed");
        check(!suspended.withdraw(100.00), "TC7: Suspended withdrawal should fail");
        balance(500.00, suspended, "TC7: Suspended balance must not change");
        check(!closed.withdraw(100.00), "TC7: Closed withdrawal should fail");
        balance(500.00, closed, "TC7: Closed balance must not change");
    }

    public static void main(String[] args) {
        String selected = args.length == 0 ? "ALL" : args[0];
        if (selected.equals("ALL") || selected.equals("TC1")) TC1();
        if (selected.equals("ALL") || selected.equals("TC2")) TC2();
        if (selected.equals("ALL") || selected.equals("TC3")) TC3();
        if (selected.equals("ALL") || selected.equals("TC4")) TC4();
        if (selected.equals("ALL") || selected.equals("TC5")) TC5();
        if (selected.equals("ALL") || selected.equals("TC6")) TC6();
        if (selected.equals("ALL") || selected.equals("TC7")) TC7();
        System.out.println(selected + " passed");
    }
}
