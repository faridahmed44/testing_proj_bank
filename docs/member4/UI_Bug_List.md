# UI Bug List

**Compiled by:** Member 4 (UI support) **UI findings from:** Member 2 (Section C lead)
**Format required by the brief:** bullet list with screenshots and notes on UI issues.

> [!IMPORTANT]
> **Status:** the repo has **no GUI yet** (no HTML, Swing or JavaFX files, and no `ClientController`).
> Part A is a ready-to-fill template based on the GUI described in the brief. Fill it in after Member 2 runs the UI tests.
> Part B lists **confirmed defects in the logic behind the UI**. Member 4 reproduced each one by running the code on 2026-12-07.
> Every one of them will show up as a wrong button state or wrong message once a GUI exists.

---

## Part A – GUI findings (to fill in from Member 2's Section C run)

Expected GUI (from the brief): text fields *Client Name, Account Number, Balance*; buttons *Deposit, Withdraw, Transfer, View Statement*; a *Status* label (Verified / Suspended / Closed); a *Notification* box for success and failure messages.

Bug entry template (copy for each bug):

- **UI-xx – <short title>**
  - **Screen / element:** e.g. Dashboard → Transfer button
  - **Account state:** e.g. Suspended
  - **Steps:** 1. … 2. … 3. …
  - **Expected:** …
  - **Actual:** …
  - **Severity:** Critical / Major / Minor / Cosmetic
  - **Screenshot:** `![UI-xx](screenshots/UI-xx.png)`
  - **Found by / test ID:** Member 2, UI-TC-xx

UI checks Member 2 should run (each failure becomes a UI-xx entry):

| Check | State | Expected |
|-------|-------|----------|
| Status label text and colour | Verified / Suspended / Closed | Shows the correct state |
| Withdraw button | Suspended, Closed | Disabled |
| Transfer button | Suspended, Closed | Disabled (the brief says "transfer disabled when Suspended") |
| Deposit button | Closed | Disabled |
| Deposit button | Suspended | **Disabled** according to the state table ("View only"). See BL-03 |
| View Statement | All states | Enabled |
| Amount field: empty, letters, `-100`, `0`, `1e309` | Verified | Validation error shown and nothing sent to `Account` |
| Withdraw more than the balance | Verified | "Insufficient funds"-type message, balance unchanged |
| Success message | Verified | e.g. "Deposit successful" and the balance field updates |
| Credit check (new feature, Section E) | Suspended | "Credit denied: account is Suspended" |

---

## Part B – Confirmed defects behind the UI (Member 4, reproduced)

- **BL-01 – Negative withdrawal increases the balance** (Critical)
  - `new Account(100,"Verified").withdraw(-50)` → returns `true` and the **balance becomes 150.0**.
  - Cause: `withdraw()` never checks `amount <= 0` (only `deposit()` does).
  - UI impact: typing `-50` in the Withdraw field adds money to the account.
  - `TransactionProcessor.transfer()` blocks negatives, but a direct withdraw does not.
  - Not caught by the current `AccountTest`. **Member 1 / Member 2: add a test.**
- **BL-02 – Zero withdrawal is accepted** (Minor)
  - `withdraw(0)` → `true`. It should be rejected the same way `deposit(0)` is.
- **BL-03 – Suspended account can deposit, but the spec says "View only"** (Major, spec conflict)
  - The state table on p.8 of the brief says Suspended = View only, illegal: Withdraw, Transfer. The code allows `deposit()` when Suspended.
  - The existing test `deposit_suspended_is_allowed` asserts the code behavior, not the spec. **Ask the instructor which one is right** (Member 3 owns the state table).
- **BL-04 – "Unverified" accounts can withdraw and transfer** (Major)
  - `new Account(100,"Unverified").withdraw(50)` → `true`, and a transfer from Unverified → `true`.
  - The state diagram starts at Unverified, but the code only blocks Closed and Suspended.
- **BL-05 – Any status string is accepted** (Major)
  - `setStatus("Frozen")` is accepted and the account then behaves like Verified (`withdraw(10)` → `true`). There is no state machine: Verify / Violation / AdminAction / Appeal transitions are not enforced. (Member 3, Section D.)
- **BL-06 – `null` status crashes** (Major)
  - `new Account(100, null).deposit(10)` → `NullPointerException`. The GUI would show a crash instead of a message.
  - Fix: use `"Closed".equals(status)`.
- **BL-07 – NaN / Infinity amounts corrupt the balance** (Major)
  - `deposit(Double.NaN)` → `true`, balance = `NaN`. `deposit(Infinity)` → `true`, balance = `Infinity`.
  - The UI must reject non-numeric or overflow input such as `1e309`.
- **BL-08 – No transfer limit** (Minor, requirement gap)
  - The brief (Section A) mentions a "transfer limit", but `transfer()` has none: transferring 1,000,000 → `true`. The limit value needs to be defined (Member 1).
- **BL-09 – Transfer to the same account is reported as success** (Minor)
  - `transfer(a, a, 30)` → `true` with no real effect. The UI would show "Transfer successful" for a no-op.

---

## Sign-off

| Item | Owner | Done |
|------|-------|------|
| GUI built or provided | Team / instructor | ☐ |
| Section C UI test run + screenshots | Member 2 | ☐ |
| Part A filled in from Member 2's results | Member 4 | ☐ |
| Part B items sent to Members 1/2/3 | Member 4 | ☐ |
| Final list handed to Member 5 for the report | Member 4 | ☐ |
