# Member 3 — State-Based Testing Results

Tested main commit `8dbe664` using JUnit and Selenium. The expected results follow the state transition matrix and the account state descriptions in Section 3 of the project guidelines.

## Test results

| Test suite | Total | Passed | Failed | Errors |
| --- | ---: | ---: | ---: | ---: |
| AccountLifecycleTest | 41 | 40 | 1 | 0 |
| AccountStateUITest | 36 | 27 | 9 | 0 |
| Total | 77 | 67 | 10 | 0 |

- All 28 combinations of the four account states and seven supported event names produced the expected final state and preserved the balance. The four unknown-event tests also passed. The current `updateStatus` method returns void, so the tests check the resulting state and balance.
- Deposit, withdrawal and transfer tests passed for all four source account states. The Java transfer tests also rejected transfers to Unverified, Suspended and Closed recipients without changing either balance.
- The lifecycle scenario passed from Unverified through verification, suspension, appeal and closure.
- All 20 admin UI state/event combinations passed. The tests checked enabled buttons, illegal-transition rejection, audit entries, the resulting status and dashboard access. A separate two-tab test confirmed that suspending an account updates an already-open dashboard.
- All six direct-handler tests on normally opened restricted dashboard and transfer pages passed.

Registration is represented by constructing an Unverified account. The Java and HTML transition methods receive events directly, so onboarding validation, KYC checks and payment of appeal fees have no separate input to test in this version.

## Defects for the final report

| ID | Test and input | Expected result | Actual result | Failed cases |
| --- | --- | --- | --- | ---: |
| SB-01 | `closedAccountCannotBeReopenedUsingStatusSetter`. Close an account holding $1,000, call `setStatus("Verified")` and deposit $100. | Status remains Closed, deposit returns false, balance remains $1,000. | Status becomes Verified, deposit returns true, balance increases to $1,100. | 1 |
| SB-02 | `restrictedDashboardCannotBeUnlockedByStatusQuery` and `restrictedTransferCannotBeUnlockedByStatusQuery`. Open each restricted account (ACC-1002, ACC-1003, ACC-1004) with the query parameter `status=Verified` and attempt a $100 deposit or transfer. | Actual status remains Suspended, Closed or Unverified, transaction buttons are disabled, balance remains $1,000. | Dashboard shows Verified and allows the deposit, leaving $1,100. Transfer button is enabled and displays Transfer successful, leaving $900. Both pages fail for all three restricted states. | 6 |
| SB-03 | `transferToRestrictedRecipientIsRejected`. From Verified ACC-1001 with $1,000, send $100 to 223456789 (Suspended), 323456789 (Closed) or 423456789 (Unverified). | Transfer is rejected and sender balance remains $1,000, consistent with Account.transfer's state checks. | GUI displays Transfer successful and reduces sender balance to $900 for all three recipients. | 3 |

SB-01 occurs because the public setter in Account assigns the status without checking the current state. SB-02 occurs because the dashboard and transfer pages prioritize the status supplied in the URL over the account's stored status. SB-03 occurs because the transfer page validates the recipient's number format but never checks the recipient's status.

The original suspended-deposit defect (BL-03) is also part of the final report. The supplied Java sample accepted a $100 deposit into a Suspended account and increased its balance from $1,000 to $1,100. The updated main implementation correctly rejects the deposit in the normal state-based Java test.

## Test execution

The results above were obtained from the following command. JaCoCo was skipped for this run because version 0.8.12 produces instrumentation errors with the installed JDK 25.

```
mvn test -Djacoco.skip=true "-Dtest=AccountLifecycleTest,AccountStateUITest"
```

The 10 failing cases are reproducible defects in the current application. All assertions retain the expected results from the specification.
