# Member 3 — Integration Testing

Baseline: main commit 1121e33. Java tests call the real ClientController, AccountService and Account. Two simulated deposit-click tests use a recording service double to verify the controller call and the displayed response. Selenium tests exercise the HTML client flows separately.

## Results

| Suite | Total | Passed | Failed | Errors |
| --- | ---: | ---: | ---: | ---: |
| ClientDepositIntegrationTest | 31 | 30 | 1 | 0 |
| ClientFlowIntegrationUITest | 8 | 5 | 3 | 0 |
| Integration total | 39 | 35 | 4 | 0 |
| State-based total | 77 | 70 | 7 | 0 |
| Member 3 total | 116 | 105 | 11 | 0 |

Java tests cover deposits, withdrawals, invalid amounts, missing accounts, restricted accounts, transfer balances and transfer limits. Browser tests cover login, transactions, statements, refresh, transfers and invalid input.

## Findings

| ID | Expected | Observed |
| --- | --- | --- |
| INT-BUG-01 | A deposited amount remains in the dashboard balance after refresh. | After depositing $100, refresh shows $1,000 instead of $1,100. The statement retains the deposit. |
| INT-BUG-02 | A successful $100 transfer debits the sender and credits the verified recipient. | The sender shows $900, but the recipient still shows $1,000 instead of $1,100. |
| INT-BUG-03 | An amount outside the finite numeric range is rejected. | A 400-digit amount shows Deposit successful, a balance of infinity and a Deposit +Infinity statement entry. |
| INT-BUG-04 | Section 4 specifies a $1,000 per-day limit. Transfers of $600 and $400 exhaust it. | The Java controller accepts a further $0.01 transfer. It checks each transfer against the limit. The per-day limit is explicitly required in Section 4. |

The browser transfer page now rejects restricted recipients. The old restricted-recipient failure is no longer reported.

## Execution

```powershell
mvn test "-Djacoco.skip=true" "-Dtest=AccountLifecycleTest,AccountStateUITest,ClientDepositIntegrationTest,ClientFlowIntegrationUITest"
```

The full project run with JaCoCo skipped executed 244 cases with 233 passed and 11 failed. No errors or skipped cases were reported. The failures above and in the state findings are retained for review.
