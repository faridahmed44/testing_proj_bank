# UI Bug List

**Compiled by:** Member 4 (UI support)  
**Sources:** Member 2's GUI & Section C suites (`DashboardUITest`, `LoginUITest`, `TransferUITest`, `AdminUITest`), Member 3's UI state/integration suites (`AccountStateUITest`, `ClientFlowIntegrationUITest`), and direct inspection of `src/main/resources/ui/` (`login.html`, `dashboard.html`, `transfer.html`, `admin.html`, `common.js`).  
**Baseline logged:** `main` (`faad0c2`, 2026-12-24) — **Re-verified on:** `main` (`ab86562`, 2026-12-25)

## UI Test Coverage Summary (Re-verified on `main` `ab86562`)

| Test Suite | Owner | Tests | Passed | Failed | Notes |
|------------|-------|------:|-------:|-------:|-------|
| `LoginUITest` | Member 2 | 14 | 14 | 0 | Format, length, role, masking, clear |
| `DashboardUITest` | Member 2 | 26 | 26 | 0 | Fields, state buttons, deposit/withdraw validation, colours |
| `TransferUITest` | Member 2 | 18 | 18 | 0 | Target validation, daily limit, disabled states, bad targets |
| `AdminUITest` | Member 2 | 6 | 6 | 0 | State transitions, audit log, closed account lock |
| `AccountStateUITest` | Member 3 | 36 | 36 | 0 | Originally exposed **UI-01** (`SB-02`); all 6 cases now pass after fix in `b5bb7d8` |
| `ClientFlowIntegrationUITest` | Member 3 | 8 | 8 | 0 | Originally exposed **UI-02**, **UI-03**, **UI-07**; all 3 regression cases now pass after fix in `b5bb7d8` |

---

## Part A – UI & UX Bugs (with Screenshots)

- **UI-01 – URL `?status=Verified` parameter overrides restricted account states (Critical — ✅ Fixed in `b5bb7d8`)**
  - **Screen / element:** `dashboard.html` and `transfer.html` → Status label and action buttons (`depositBtn`, `withdrawBtn`, `transferBtn`, `sendBtn`)
  - **Account states affected:** `Suspended` (`ACC-1002`), `Closed` (`ACC-1003`), `Unverified` (`ACC-1004`)
  - **Steps:**
    1. Open `dashboard.html?id=ACC-1003` (Omar Doe, Closed) — buttons are disabled as expected.
    2. Change the URL to `dashboard.html?id=ACC-1003&status=Verified` (or `transfer.html?id=ACC-1003&status=Verified`).
    3. Enter `100` in Amount and click **Deposit**.
  - **Expected:** Account remains `Closed` (loaded from stored status) and all transaction buttons stay disabled.
  - **Actual:** `status()` in `dashboard.html` (line 28) and `transfer.html` (line 22) prioritizes `q.get("status")` over `getStatus(id)`. The Closed account displays `Verified` in green, unlocks all buttons, and permits deposits and transfers.
  - **Cross-reference:** Member 3 `SB-02` (`AccountStateUITest` — 6 failing tests on `faad0c2`; **verified fixed** in `b5bb7d8`, where `status()` now reads only `getStatus(id)`).
  - **Screenshots:**
    - Expected (Closed account locked):
      ![UI-01 reference Closed account](screenshots/UI-01_reference_closed_account.png)
    - Bug (same Closed account unlocked via `?status=Verified`):
      ![UI-01 status override on Closed account](screenshots/UI-01_status_override_closed_account.png)

- **UI-02 – Balance is not persisted across refresh and can be spoofed via URL `?balance=` (Critical — 🟡 Refresh persistence Fixed in `b5bb7d8`; initial URL seeding still Open)**
  - **Screen / element:** `dashboard.html` and `transfer.html` → `balance` input
  - **Account state:** `Verified` (`ACC-1001`)
  - **Steps:**
    1. Open `dashboard.html?id=ACC-1001&balance=1000`, deposit `100` (balance becomes `$1,100.00`), then refresh the page and click **View Statement**.
    2. Separately, open `dashboard.html?id=ACC-1001&balance=99999999`.
  - **Expected:** Balance persists in storage (`$1,100.00` after refresh) and cannot be set arbitrarily from the query string.
  - **Actual:** Balance is held only in a page-local JS variable initialized from `q.get("balance") || "1000"`. Refreshing resets the balance to `$1,000.00` even though the statement in `localStorage` still shows `Deposit +100.00`. Changing `?balance=99999999` immediately gives the client `$99,999,999.00`.
  - **Cross-reference:** Member 3 `INT-BUG-01` (`ClientFlowIntegrationUITest.depositPersistsWhenDashboardIsReloaded` — **refresh persistence verified fixed** in `b5bb7d8` via `localStorage` `getBalance`/`setBalance`; `?balance=` still seeds the initial balance when no saved balance exists).
  - **Screenshots:**
    - Balance reset to `$1,000.00` after refresh while statement shows `Deposit +100.00`:
      ![UI-02 refresh loses balance](screenshots/UI-10_refresh_loses_balance.png)
    - Balance spoofed through URL query parameter:
      ![UI-02 balance spoofed from URL](screenshots/UI-02_balance_from_url.png)

- **UI-03 – Extremely large numeric deposit overflows to `Infinity` and corrupts balance to `$∞` (Major — ✅ Fixed in `b5bb7d8`)**
  - **Screen / element:** `dashboard.html` → `amount` input, `depositBtn`, `balance`, `statement`
  - **Account state:** `Verified` (`ACC-1001`)
  - **Steps:**
    1. Open `dashboard.html?id=ACC-1001&balance=1000`.
    2. Enter 400 digits of `9` into `amount`, click **Deposit**, then click **View Statement**.
  - **Expected:** Validation error `"Please enter a valid amount"`; balance stays `$1,000.00` and statement stays empty.
  - **Actual:** `parseAmount()` in `common.js` checks `/^-?\d+(\.\d{1,2})?$/` without checking `Number.isFinite()`. `Number("999...9")` evaluates to `Infinity`, displays `"Deposit successful"`, changes balance to `$∞`, and records `"Deposit +Infinity"` in the statement.
  - **Cross-reference:** Member 3 `INT-BUG-03` (`ClientFlowIntegrationUITest.excessivelyLargeDepositDoesNotCorruptVisibleBalance` — **verified fixed** in `b5bb7d8`, where `parseAmount()` now checks `Number.isFinite(n)`).
  - **Screenshot:**
    ![UI-03 400-digit deposit overflows to Infinity](screenshots/UI-03_infinity_deposit.png)

- **UI-04 – Unknown account ID in URL crashes page rendering with blank fields (Major — ❌ Still Open)**
  - **Screen / element:** `dashboard.html` / `transfer.html` → entire form
  - **Steps:** Open `dashboard.html?id=ACC-9999`.
  - **Expected:** Friendly error message (e.g. `"Account not found"`) or redirect to `login.html`, with all buttons disabled.
  - **Actual:** `USERS[id].clientName` throws an uncaught `TypeError: Cannot read properties of undefined`. All inputs remain empty, no error message is shown, and the action buttons remain enabled.
  - **Screenshot:**
    ![UI-04 unknown account ID leaves dashboard blank](screenshots/UI-04_unknown_id_blank_page.png)

- **UI-05 – Administrator ID (`ACC-9001`) renders `undefined` fields on client dashboard (Major — ❌ Still Open)**
  - **Screen / element:** `dashboard.html` → `accountNumber`, `status`
  - **Steps:** Open `dashboard.html?id=ACC-9001`.
  - **Expected:** Redirect to `admin.html` or show an authorization error.
  - **Actual:** Because `ACC-9001` has no `accountNumber` or `status` in `USERS`, the page renders `Client Name: Admin`, `Account Number: undefined`, and `Status: undefined`.
  - **Screenshot:**
    ![UI-05 admin ID on client dashboard](screenshots/UI-05_admin_id_on_dashboard.png)

- **UI-06 – Admin panel (`admin.html`) has no authentication guard (Major — ❌ Still Open)**
  - **Screen / element:** `admin.html` → Account Management table and action buttons
  - **Steps:** Open `admin.html` directly without signing in through `login.html`.
  - **Expected:** Unauthenticated users are redirected to `login.html`.
  - **Actual:** The full admin dashboard loads immediately and allows changing any client's status (Verify, Reject, Violation, Close, Appeal).
  - **Screenshot:**
    ![UI-06 admin page accessible without login](screenshots/UI-06_admin_page_no_login.png)

- **UI-07 – Successful UI transfer debits sender but never credits recipient (Major — ✅ Fixed in `b5bb7d8`)**
  - **Screen / element:** `transfer.html` → `sendBtn` handler
  - **Account state:** `Verified` sender (`ACC-1001`) → `Verified` recipient (`ACC-1005`, `987654321`)
  - **Steps:**
    1. Log in as `ACC-1001`, transfer `$100` to `987654321`.
    2. Open `dashboard.html?id=ACC-1005`.
  - **Expected:** Sender balance is `$900.00` and recipient balance is `$1,100.00`.
  - **Actual:** `transfer.html` subtracts from the local `balance` variable and logs the sender's entry, but never updates or persists the recipient's balance, so `ACC-1005` still displays `$1,000.00`.
  - **Cross-reference:** Member 3 `INT-BUG-02` (`ClientFlowIntegrationUITest.transferDebitsSenderAndCreditsVerifiedRecipient` — **verified fixed** in `b5bb7d8`, where `transfer.html` now calls `setBalance(target, getBalance(target) + amount)`).

- **UI-08 – Inconsistent currency formatting between Dashboard and Transfer pages (Minor / UX — ❌ Still Open)**
  - **Screen / element:** `dashboard.html` vs `transfer.html` → `balance` input
  - **Steps:** Open `dashboard.html?id=ACC-1001&balance=1000` and `transfer.html?id=ACC-1001&balance=1000`.
  - **Expected:** Both screens format currency consistently (with thousands separators: `$1,000.00`).
  - **Actual:** `dashboard.html` uses `toLocaleString("en-US", ...)` and shows `$1,000.00`, while `transfer.html` uses `toFixed(2)` and shows `$1000.00` without a comma.
  - **Screenshots:**
    - Dashboard (`$1,000.00`):
      ![UI-08 dashboard balance formatting](screenshots/UI-07_dashboard_balance_format.png)
    - Transfer page (`$1000.00`):
      ![UI-08 transfer balance formatting](screenshots/UI-07_transfer_balance_format.png)

- **UI-09 – Transfer page displays a "Transfer failed" error immediately on page load for restricted accounts (Minor / UX — ❌ Still Open)**
  - **Screen / element:** `transfer.html` → `msg` notification box
  - **Steps:** Open `transfer.html?id=ACC-1002` (Suspended).
  - **Expected:** Send button disabled with an informational banner such as `"Transfers are disabled while your account is Suspended."`
  - **Actual:** `render()` immediately writes `"Transfer failed: Check status, balance, or transfer limit ($1,000.00)"` even though the user has not submitted a transfer.
  - **Screenshot:**
    ![UI-09 transfer failure message shown on initial load](screenshots/UI-09_transfer_error_on_load.png)

- **UI-10 – Missing navigation/feature UX controls: no Logout button, unused Target Account field, and no Credit Score Check UI (Minor / UX — ❌ Still Open)**
  - **Screen / element:** `dashboard.html`, `transfer.html`, `admin.html`
  - **Notes:**
    - None of the authenticated pages have a **Logout** button to return to `login.html`.
    - `dashboard.html` shows a `Target Account Number` text box even though transfers are executed on `transfer.html` (it only forwards the string as a query parameter).
    - The new TDD feature **Client Credit Score Check** (`CreditScoreChecker`, Section E) is implemented and verified in Java, but has not yet been wired into `dashboard.html`.

---

## Part B – Backend Logic Defects (Re-verified on `main` `ab86562` + updated TDD, 2026-12-25)

The nine logic defects originally logged by Member 4 on 2026-12-07 were re-tested against the latest Java implementation (`Account`, `AccountService`, `ClientController`, `TransactionProcessor`, `CreditScoreChecker`):

| ID | Original Defect | Current Status (2026-12-25) | Verification Notes |
|----|-----------------|-----------------------------|--------------------|
| **BL-01** | Negative withdrawal increased balance (`withdraw(-50)` → `true`) | ✅ **Fixed** | `Account.withdraw()` rejects `amount <= 0` (returns `false`, balance unchanged). |
| **BL-02** | Zero withdrawal accepted (`withdraw(0)` → `true`) | ✅ **Fixed** | `Account.withdraw(0)` returns `false`. |
| **BL-03** | Suspended account could deposit despite "View only" state table | ✅ **Fixed** | `Account.deposit()` requires `status.equals("Verified")`. |
| **BL-04** | Unverified account could withdraw and transfer | ✅ **Fixed** | Both `withdraw()` and `transfer()` require `status.equals("Verified")`. |
| **BL-05** | Arbitrary `setStatus()` bypassed state machine | ✅ **Fixed** | `updateStatus()` enforces legal transitions and `setStatus()` now preserves `Closed` as terminal (`7b967ec`; Member 3 `SB-01` now passes). |
| **BL-06** | `null` status crashes with `NullPointerException` | ❌ **Still open** | `new Account("A", 100, null).deposit(10)` and `updateStatus(null)` still throw `NullPointerException`. (`CreditScoreChecker.isAllowed` is null-safe via `"Verified".equals(accountStatus)`.) |
| **BL-07** | `NaN` / `Infinity` amounts corrupted balance | ✅ **Fixed** | Java guards with `Double.isFinite(amount)` and HTML `parseAmount()` now guards with `Number.isFinite(n)` (`b5bb7d8`). |
| **BL-08** | No transfer limit | ✅ **Fixed** | `ClientController` enforces cumulative `$1,000.00` per-day limit via `sentToday` (`b5bb7d8`; Member 3 `INT-BUG-04` now passes). |
| **BL-09** | Transfer to the same account succeeded as no-op | ✅ **Fixed** | `Account.transfer()` rejects `targetAccount == this` and `transfer.html` shows `"Cannot transfer to the same account"`. |

---

## Sign-off

| Item | Owner | Done |
|------|-------|------|
| GUI built and Selenium suites implemented (`Login`, `Dashboard`, `Transfer`, `Admin`) | Member 2 | ☑ |
| State & integration UI suites executed (`AccountStateUITest`, `ClientFlowIntegrationUITest`) | Member 3 | ☑ |
| Part A completed with 10 UI/UX bugs and 11 screenshots (`docs/member4/screenshots/`) | Member 4 | ☑ |
| Part A & Part B defect statuses re-verified against `main` (`ab86562`) | Member 4 | ☑ |
| Updated TDD review checklist & sign-off completed in `docs/member4/TDD_Test_Plan.md` | Member 4 | ☑ |
| Final docs ready for Member 5's report & presentation assembly | Member 4 | ☑ |
