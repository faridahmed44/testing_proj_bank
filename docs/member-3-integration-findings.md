# Member 3 — Integration Testing Results

The tests use the Java account and account service from main commit `8dbe664`. A ClientController was added to connect them to the simulated client screen. The existing HTML pages run their own JavaScript, so their browser flows were tested separately with Selenium.

## Java integration

`ClientDepositIntegrationTest` simulates the GUI input and passes each request to the controller. The controller uses the real AccountService and Account. A test service records the number of deposit and withdrawal calls while delegating the processing to the real service.

| Test scenario | Expected and observed result | Cases |
| --- | --- | ---: |
| Valid deposit and sequential deposit/withdrawal | Success messages and updated account and displayed balances | 2 |
| Invalid amount (blank, text, non-finite, too many decimals, zero or negative) | Appropriate error, no transaction-service call, unchanged balance | 8 |
| Input larger than the representable numeric range | Rejected before processing, balance unchanged | 1 |
| Unverified, Suspended or Closed account | Deposit and withdrawal rejected, balance unchanged | 3 |
| Missing account | Account not found, existing balances unchanged | 1 |
| Withdrawal above available balance | Insufficient funds, balance unchanged | 1 |
| Valid transfer | Source debited and recipient credited by the same amount | 1 |
| Cumulative daily limit and next-day reset | $1,000 accepted in total, further transfer rejected, next-day transfer accepted | 1 |
| Restricted source or recipient | Transfer rejected, both balances unchanged | 6 |
| Missing transfer recipient | Account not found, source balance unchanged | 1 |
| Invalid transfer amount | Transfer rejected, both balances unchanged | 7 |
| Transfer above available balance | Rejected, both balances unchanged | 1 |
| Transfer to same account | Rejected, balance unchanged | 1 |
| Daily limit for two different source accounts | Each source has its own daily allowance | 1 |
| Failed transfer followed by valid transfer | Failed request does not consume the allowance | 1 |

All 36 Java integration cases passed. The controller holds the daily allowance in memory for the simulated session and uses a clock to verify the next-day reset. These tests use the account numbers from the current GUI fixtures, and the screen simulation checks the messages and balances exposed by the controller.

## Browser flow results

| Scenario | Expected result | Observed result |
| --- | --- | --- |
| Log in as ACC-1001, deposit $200, withdraw $350 | Both success messages, balance $850, both transactions in statement | Passed |
| Deposit $100 then refresh the dashboard | Balance $1,100 and deposit in statement | Failed, balance $1,000 and deposit remains in statement |
| Verify ACC-1004, transfer $100 from ACC-1001 to ACC-1004 | Sender ends at $900, recipient ends at $1,100 | Failed, sender shows $900 after returning to dashboard, but recipient still shows $1,000 |
| Enter 400 digits of 9 as the deposit amount | Invalid amount error, balance stays $1,000, no transaction logged | Failed, Deposit successful, balance displayed as $∞, statement shows Deposit +Infinity |

## Defects for the final report

| ID | Defect | Test and cause |
| --- | --- | --- |
| INT-BUG-01 | A successful deposit disappears from the displayed balance on dashboard refresh. | `depositPersistsWhenDashboardIsReloaded`. Dashboard balance is initialized from the URL and updated only in a local JavaScript variable. Transaction logs persist, resulting in an inconsistent balance and statement. |
| INT-BUG-02 | Transfer confirmation and sender debit occur without the recipient receiving the money. | `transferDebitsSenderAndCreditsVerifiedRecipient`. The transfer page updates only the sender's local balance and activity. The verified recipient starts at $1,000 and still shows $1,000 after receiving $100. |
| INT-BUG-03 | A deposit outside the finite numeric range is accepted by the GUI. | `excessivelyLargeDepositDoesNotCorruptVisibleBalance`. The amount format matches the regular expression, but conversion with Number produces Infinity and the dashboard does not check that the result is finite. |

## Execution summary

| Test suite | Total | Passed | Failed |
| --- | ---: | ---: | ---: |
| ClientDepositIntegrationTest | 36 | 36 | 0 |
| ClientFlowIntegrationUITest | 4 | 1 | 3 |
| Integration total | 40 | 37 | 3 |
| State-Based total | 77 | 67 | 10 |
| Combined Member 3 suite | 117 | 104 | 13 |

The combined run used JUnit and Selenium. There were no test execution errors or skipped cases. JaCoCo was disabled for the run because the version in the project's POM produces instrumentation errors on JDK 25.

```
mvn test -Djacoco.skip=true "-Dtest=AccountLifecycleTest,AccountStateUITest,ClientDepositIntegrationTest,ClientFlowIntegrationUITest"
```
