# Member 3 — State-Based and Integration Testing

## Section D — Account lifecycle

The main term project PDF is the primary reference. Its written transition list explicitly places Appeal on Suspended → Verified, and its State-Based Testing table specifies view-only access for Suspended accounts. These written rules govern the tests where the diagrams or sample code differ. Closed is terminal. Section 3 of the Word guidelines supplies the detailed guard conditions and distinguishes AdminReject from AdminClose. The test scenarios assume authorized events after the applicable business guards have been satisfied.

Registration is modeled by constructing an Unverified account. KYC evaluation, fee collection, and real-time synchronization with an administrator screen are outside the account transition API. The legacy unrestricted status setter was removed so existing account instances change state through the transition API.

### Transition matrix

Each cell states the expected outcome and resulting state. Rejection returns false. Acceptance returns true. Each matrix case starts at $1,000 and checks that the balance stays at $1,000. Actual results matched every cell.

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

The chained scenario verifies a new Unverified account, suspends it, attempts a withdrawal, appeals, withdraws $50 and then closes it. The suspended withdrawal failed at $1,000. Appeal restored Verified access and the next withdrawal left $950. After closure, both an appeal and deposit failed, leaving the account Closed at $950.

Transfer coverage here concerns state-dependent access in the existing HTML. Its current $5,000 per-transfer constant differs from the Word guidelines' $1,000 per-transaction and daily limit. Browser balances are local to the prototype.

### BL-03 — Suspended account can deposit in the supplied sample

The teaching assistant confirmed that the state model governs this case and that allowing the deposit in the sample is a defect.

| Reproduction | Expected from the state model | Observed in BankingSystemCodePackage.java | Result on the team branch |
| --- | --- | --- | --- |
| Create a Suspended account with $1,000 and call `deposit(100)` | Returns false and keeps $1,000 | Returned true and increased the balance to $1,100 | `AccountLifecycleTest.transactionAccessDependsOnState` passes for Suspended and verifies false and a $1,000 balance |

The supplied sample checks for Closed status and an invalid amount, so a positive deposit passes when the status is Suspended. The team's account implementation requires Verified status for a deposit.

## Deposit integration

The simulated GUI sends a deposit request to the Java ClientController. A stub supplies account lookup and records calls. The controller enforces input validation before lookup and delegates state checks and balance updates to the real Account. The simulated GUI displays the controller response. The separate Selenium checks exercise the static browser UI, which has its own JavaScript balance and does not call this controller.

| Case | Preconditions and input | Expected notification and result | Actual |
| --- | --- | --- | --- |
| INT-01 | Verified ACC-1001, $1,000, enter 100.50 | Deposit successful. Display and account balance $1,100.50. One lookup. | Matched |
| INT-02 | Verified ACC-1001, $1,000, enter blank, abc, 0, -50, NaN, Infinity, or 1e400 in separate runs | Please enter a valid amount. Balance $1,000. Zero lookups. | Matched in all 7 cases |
| INT-03 | ACC-1001 at $1,000, enter 100 in each of Unverified, Suspended, and Closed | Deposit failed: Account is not Verified. Balance $1,000. One lookup. | Matched in all 3 cases |
| INT-04 | Missing ACC-9999, enter 100 | Deposit failed: Account not found. Existing account balance $1,000. One lookup. | Matched |

## Mutation Task 3 — Results for Member 1

The 13 existing AccountTest cases ran against the original Account from commit f5b27c9 and against six isolated variants of that same file. Each variant applied one edit. The original passed all 13 cases. The table lists a detecting test and the assertion difference for each mutant.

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
