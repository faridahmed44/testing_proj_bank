# Member 3 — Integration Testing

Baseline: main commit b5bb7d8. Java integration tests exercise ClientController, AccountService and Account. Two simulated deposit-click tests use a recording service double. Selenium tests exercise the separate HTML flows.

## Results

| Suite | Total | Passed | Failed | Errors |
| --- | ---: | ---: | ---: | ---: |
| ClientDepositIntegrationTest | 46 | 42 | 4 | 0 |
| ClientFlowIntegrationUITest | 8 | 8 | 0 | 0 |
| Integration total | 54 | 50 | 4 | 0 |
| State-based total | 77 | 77 | 0 | 0 |
| Member 3 total | 131 | 127 | 4 | 0 |

## Open finding

INT-BUG-05 — The controller does not validate the credit-score range for withdrawals and transfers. For Verified accounts with scores 299 or 851, the tests expect IllegalArgumentException with the specified message and unchanged balances. The controller returns a denial for 299 without throwing. For 851 it approves the $501 request, changing balances. Four cases failed. TransactionProcessor validates the range when called directly.

Credit threshold tests at 500 and 500.01, including scores 599 and 600, pass. Restricted accounts remain blocked in the tested flows.

## Previous findings

INT-BUG-01 (refresh balance), INT-BUG-02 (recipient credit), INT-BUG-03 (non-finite deposit) and INT-BUG-04 (cumulative daily limit) now pass their regression tests. The Java daily-limit test accepts $600 and $400 and rejects a further $0.01.

## Execution

```powershell
mvn test "-Djacoco.skip=true" "-Dtest=AccountLifecycleTest,AccountStateUITest,ClientDepositIntegrationTest,ClientFlowIntegrationUITest"
```

The full project run executed 264 cases with 260 passed and 4 failed, with no errors or skipped cases. JaCoCo was skipped. Selenium required a temporary Java loopback compatibility workaround, used only for the local run. The four failures are retained as evidence of the open finding.
