# Member 3 — State-Based Testing

Baseline: main commit 1121e33. Tests use the account state matrix and state descriptions from the project guidelines.

## Results

| Suite | Total | Passed | Failed | Errors |
| --- | ---: | ---: | ---: | ---: |
| AccountLifecycleTest | 41 | 40 | 1 | 0 |
| AccountStateUITest | 36 | 30 | 6 | 0 |
| Total | 77 | 70 | 7 | 0 |

The transition and transaction tests pass for the tested states and events. The admin UI transition tests and restricted-recipient tests pass. The Java deposit test confirms that a Suspended account rejects deposits.

Registration is represented by constructing an Unverified account. The tested transition APIs receive events directly, so KYC documents and appeal fees have no separate inputs in this implementation.

## Expected transition matrix

The table follows the transition list in Section 3. A dash means the state must remain unchanged for an invalid event. The Java sample also accepts Verify and AdminAction. The PDF describes AdminAction as closing an account without specifying its source state. The Java tests treat it as a closure alias, including for Unverified accounts.

| Current state | Event | Guard | Target |
| --- | --- | --- | --- |
| Initial | Register | Valid onboarding data | Unverified |
| Unverified | AdminVerify | KYC verified by admin | Verified |
| Unverified | AdminReject | Invalid documents or timeout | Closed |
| Verified | Violation | Suspicious activity or fraud detected | Suspended |
| Verified | AdminClose | Client request or compliance closure | Closed |
| Suspended | Appeal | Appeal submitted and fee paid | Verified |
| Suspended | AdminClose | Unresolved violation or permanent ban | Closed |
| Any other state/event pair | Invalid event | No matching guard | — |

Verified accounts can transact. Unverified and Suspended accounts have view-only access. Closed accounts remain terminal. The implementation receives events directly, so the KYC and fee guards cannot be independently exercised.
## Findings

| ID | Expected | Observed | Failed cases |
| --- | --- | --- | ---: |
| SB-01 | A Closed account remains Closed and rejects a deposit. | Calling setStatus("Verified") changes the state and permits a $100 deposit, increasing the balance from $1,000 to $1,100. | 1 |
| SB-02 | Restricted accounts remain restricted on the dashboard and transfer page. | A status query parameter overrides the displayed account state and permits the tested transaction. Observed for Suspended, Closed and Unverified accounts on both pages. | 6 |

The earlier suspended-deposit issue in the supplied sample is fixed in the current Java Account implementation.

## Execution

```powershell
mvn test "-Djacoco.skip=true" "-Dtest=AccountLifecycleTest,AccountStateUITest"
```

JUnit and Selenium ran without errors or skipped cases. JaCoCo was skipped for this run.
