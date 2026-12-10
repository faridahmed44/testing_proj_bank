# Member 3 — State-Based and Integration Testing

## Section D — Account lifecycle

I tested how an account changes state and which transactions it can perform in each state. I followed the written rules in the project PDF and used Section 3 of the Word guidelines for the details of each event. The tests expect Appeal to move a Suspended account back to Verified. A Closed account stays Closed.

For registration, I started with an Unverified account. For events such as AdminVerify and Appeal, the tests start after the KYC check or fee payment and check what happens to the account when it receives the event.

### Transition matrix

Each test starts with $1,000. I checked whether the event was accepted, what state the account ended up in, and whether its balance stayed at $1,000. All tested combinations passed.

| Starting state | Verify / AdminVerify | Violation | AdminReject | AdminClose | Appeal | AdminAction |
| --- | --- | --- | --- | --- | --- | --- |
| Unverified | Accept → Verified | Reject → Unverified | Accept → Closed | Reject → Unverified | Reject → Unverified | Accept → Closed |
| Verified | Reject → Verified | Accept → Suspended | Reject → Verified | Accept → Closed | Reject → Verified | Accept → Closed |
| Suspended | Reject → Suspended | Reject → Suspended | Reject → Suspended | Accept → Closed | Accept → Verified | Accept → Closed |
| Closed | Reject → Closed | Reject → Closed | Reject → Closed | Reject → Closed | Reject → Closed | Reject → Closed |

The suite tests Verify in all four states and confirms the AdminVerify alias on its legal source. AdminAction is the legacy shorthand for Reject while Unverified and Close while Verified or Suspended. An unknown trigger on a Verified account returns false and preserves its state and balance.

### State-dependent scenarios

The account starts with $1,000. Each row exercises a $100 deposit followed by a $50 withdrawal. Selenium verifies the dashboard/transfer handlers for the restricted states. The existing DashboardUITest also verifies button availability and keeps View Statement available in all four states.

| State | Expected deposit / withdrawal and final balance | Expected transfer access | Actual |
| --- | --- | --- | --- |
| Unverified | Reject both, $1,000 | Disabled, handler rejects | Matched |
| Verified | Accept both, $1,050 | Enabled, opens transfer form | Matched |
| Suspended | Reject both, $1,000 | Disabled, handler rejects | Matched |
| Closed | Reject both, $1,000 | Disabled, handler rejects | Matched |

I also ran several events on the same account. After verification and suspension, a $50 withdrawal was rejected and the balance stayed at $1,000. After Appeal, the withdrawal succeeded and the balance became $950. I then closed the account and tried another appeal and deposit. Both were rejected, and the balance stayed at $950.

Transfer coverage here concerns state-dependent access in the existing HTML. Its current $5,000 per-transfer constant differs from the Word guidelines' $1,000 per-transaction and daily limit. Browser balances are local to the prototype.

### BL-03 — Suspended account can deposit in the supplied sample

The teaching assistant confirmed that the state model governs this case and that allowing the deposit in the sample is a defect.

| Reproduction | Expected from the state model | Observed in BankingSystemCodePackage.java | Result on the team branch |
| --- | --- | --- | --- |
| Create a Suspended account with $1,000 and call `deposit(100)` | Returns false and keeps $1,000 | Returned true and increased the balance to $1,100 | `AccountLifecycleTest.transactionAccessDependsOnState` passes for Suspended and verifies false and a $1,000 balance |

The supplied sample checks for Closed status and an invalid amount, so a positive deposit passes when the status is Suspended. The team's account implementation requires Verified status for a deposit.

## Deposit integration

I simulated a click on Deposit and sent the request to the Java controller. A stub returned the account for ACC-1001 and counted how often the controller looked it up. The controller checked the amount, and the real Account handled the deposit. I checked the message and balance shown by the simulated screen. I also used Selenium to check the buttons on the HTML pages, which run their own JavaScript.

| Case | Preconditions and input | Expected notification and result | Actual |
| --- | --- | --- | --- |
| INT-01 | Verified ACC-1001, $1,000, enter 100.50 | Deposit successful. Display and account balance $1,100.50. One lookup. | Matched |
| INT-02 | Verified ACC-1001, $1,000, enter blank, abc, 0, -50, NaN, Infinity, or 1e400 in separate runs | Please enter a valid amount. Balance $1,000. Zero lookups. | Matched in all 7 cases |
| INT-03 | ACC-1001 at $1,000, enter 100 in each of Unverified, Suspended, and Closed | Deposit failed: Account is not Verified. Balance $1,000. One lookup. | Matched in all 3 cases |
| INT-04 | Missing ACC-9999, enter 100 | Deposit failed: Account not found. Existing account balance $1,000. One lookup. | Matched |

## Mutation Task 3 — Results for Member 1

For the task shared with Member 1, I ran the 13 existing AccountTest cases on the team's baseline from commit f5b27c9. All 13 passed. Then I ran the same tests against six copies of Account, each with one change. The table shows one input that caught each change.

| Mutant | Edit | Detecting input, starting with $1,000 | Original result | Mutant result | Outcome |
| --- | --- | --- | --- | --- | --- |
| M1 | Deposit amount <= 0 → amount < 0 | Verified, deposit $0 | false | true | Killed |
| M2 | Remove Closed check from deposit | Closed, deposit $100 | false | true | Killed |
| M3 | Deposit balance += amount → balance -= amount | Verified, deposit $100 | Balance $1,100 | Balance $900 | Killed |
| M4 | Withdrawal amount > balance → amount >= balance | Verified, withdraw $1,000 | true | false | Killed |
| M5 | Remove Suspended check from withdrawal | Suspended, withdraw $100 | false | true | Killed |
| M6 | Withdrawal balance -= amount → balance += amount | Verified, withdraw $400 | Balance $600 | Balance $1,400 | Killed |

The mutation score was 100% (6 killed out of 6, with 0 equivalent mutants).

## Reproduction

Run from the repository root with Java, Maven, and Chrome available.

~~~powershell
mvn test
mvn test "-Dtest=AccountLifecycleTest,ClientDepositIntegrationTest,AccountStateUITest"
~~~

The full run passed 96 tests. Member 3 added 31 lifecycle cases, 12 deposit integration cases, and 6 Selenium state-access cases. Maven Surefire writes per-suite XML and text results to target/surefire-reports.
