# Section E – TDD: "Client Credit Score Check" (Updated Guidelines)

**Owner (test plan, boundary review & verification):** Member 4  
**Implementation (green/refactor, transaction & loan integration, TDD summary):** Member 5  
**Files:**
- Credit policy checker: `src/main/java/org/example/CreditScoreChecker.java`
- Unit & boundary tests: `src/test/java/org/example/CreditScoreCheckerTest.java` (32 executions)
- Controller integration: `src/main/java/org/example/ClientController.java`, `src/main/java/org/example/TransactionProcessor.java`
- Transaction & simulated loan tests: `src/test/java/org/example/ClientControllerTest.java`, `src/test/java/org/example/LoanCreditCheckTest.java` (13 executions)
- Member 5 TDD summary & screenshots: `docs/member5/TDD Summary.md`, `docs/member5/test-runs/`

> **Evolution note:** The first TDD iteration (`member4-tdd-credit-score` / `member5-credit-score-updated`) modeled a standalone credit-line eligibility check at score 670. Following the updated Term Project Guidelines (Sections 4 and 7), Member 5 and Member 4 aligned the TDD feature to **individual transaction & simulated loan credit checks** (`CreditScoreChecker.isAllowed(creditScore, amount, accountStatus)`), verified across `CreditScoreChecker`, `TransactionProcessor`, and `ClientController`.

---

## 1. Feature description

Before executing a withdrawal, transfer, or simulated loan request, the banking system validates the client's account state and credit score against the requested amount. Restricted accounts are rejected first, invalid credit scores raise a standardized exception on Verified accounts, low-value requests pass automatically, and high-value requests require a minimum credit score.

## 2. Requirements (expected behavior)

| ID | Requirement |
|----|-------------|
| **R1** | **Account state precedence:** `Closed`, `Suspended`, and `Unverified` (and any non-`"Verified"` or `null`) accounts are rejected (`false`) **before** credit-score range validation, without throwing `IllegalArgumentException` or `NullPointerException`. |
| **R2** | **Score range validation (Verified accounts):** Scores outside **[300, 850]** throw `IllegalArgumentException` with the exact message `"Invalid credit score. Score must be between 300 and 850."`. |
| **R3** | **Low-value threshold:** For a `Verified` account with a valid score (`300–850`), requests **up to `$500.00`** (`amount <= 500.0`) pass the credit check (`true`). |
| **R4** | **High-value threshold:** For a `Verified` account with a valid score, requests **above `$500.00`** (`amount > 500.0`) require a credit score of **at least `600`** (`creditScore >= 600`). Otherwise the check returns `false` and the controller returns `"Transaction denied: Credit score below 600 threshold for high-value requests."` without changing balances. |
| **R5** | **Controller & simulated loan integration:** `ClientController` enforces `CreditScoreChecker.isAllowed(...)` before `handleWithdrawal()`, `handleTransfer()` (alongside cumulative `$1,000.00` daily limits), and `handleLoanCreditCheck()` (simulated loan decision without disbursing funds). `TransactionProcessor.validateTransactionMetrics()` delegates to the same shared checker. |

---

## 3. Test design

### 3.1 Equivalence partitions

| Dimension | Partition | Values / Range | Expected |
|-----------|-----------|----------------|----------|
| **Account status** | Valid active | `"Verified"` | Proceeds to score & amount rules |
| **Account status** | Restricted / invalid | `"Closed"`, `"Suspended"`, `"Unverified"`, `"verified"`, `""`, `null` | Returns `false` before score validation (no exception) |
| **Credit score** *(Verified)* | Invalid low | `< 300` | `IllegalArgumentException("Invalid credit score. Score must be between 300 and 850.")` |
| **Credit score** *(Verified)* | Low valid | `300 – 599` | Allowed if `amount <= 500.00`; denied if `amount > 500.00` |
| **Credit score** *(Verified)* | High valid | `600 – 850` | Allowed for both low-value and high-value requests |
| **Credit score** *(Verified)* | Invalid high | `> 850` | `IllegalArgumentException("Invalid credit score. Score must be between 300 and 850.")` |
| **Amount** *(Verified, valid score)* | Low value | `<= 500.00` | Passes credit check regardless of valid score (`300–850`) |
| **Amount** *(Verified, valid score)* | High value | `> 500.00` | Passes only if `creditScore >= 600` |

### 3.2 Boundary values

- **Credit score edges:** `Integer.MIN_VALUE`, `-1`, `0`, `299 | 300`, `599 | 600`, `850 | 851`, `Integer.MAX_VALUE`
- **Amount edges:** `500.00 | 500.01` (plus `0`, `-1`, `NaN`, `Infinity` in `LoanCreditCheckTest`)

---

## 4. Test cases

### 4.1 `CreditScoreCheckerTest` (Member 4 expanded boundary suite — 32 executions)

| Test ID | Req | Inputs (status, score, amount) | Expected result | Technique |
|---------|-----|--------------------------------|-----------------|-----------|
| **TDD-01** | R3, R4 | `Verified`, `(300, 100)`, `(300, 500)`, `(300, 500.01)`, `(400, 100)`, `(599, 500)`, `(599, 500.01)`, `(600, 500)`, `(600, 500.01)`, `(850, 500)`, `(850, 600)` | `true, true, false, true, true, false, true, true, true, true` | BVA / EP |
| **TDD-02** | R2 | `Verified`, score in `{MIN_INT, -1, 0, 299, 851, 1000, MAX_INT}`, amount `100.00` | `IllegalArgumentException` with exact range message | BVA / EP |
| **TDD-03** | R2 | `Verified`, score in `{299, 851}`, amount `600.00` | `IllegalArgumentException` with exact range message | BVA |
| **TDD-04** | R1 | `Closed / Suspended / Unverified` with scores `700, 299, 851`; `"verified"` / `""` with `700`; amount `600.00` | `false` (no exception — state checked before score) | State precedence |
| **TDD-05** | R1 | `null` status with `(299, 600.00)` and `(700, 100.00)` | `false` (no `NullPointerException` or score exception) | Robustness |

### 4.2 Controller & Simulated Loan TDD Tests (`ClientControllerTest` & `LoanCreditCheckTest`)

- **Withdrawal & transfer credit checks (`ClientControllerTest`):** verifies score `599` blocks `500.01` with `TransactionProcessor.CREDIT_DENIED` without changing balances, allows `500.00`, score `600` allows `500.01`, and stored invalid score `851` throws `IllegalArgumentException` before changing balances.
- **Simulated loan requests (`LoanCreditCheckTest`, 13 executions):** covers `599/600` at `$500/$500.01`, restricted states (`Closed`, `Suspended`, `Unverified`) checked before invalid score `299`, invalid stored scores `299`/`851`, invalid amounts (`0`, `-1`, `NaN`, `Infinity`), missing account, and zero balance change.

---

## 5. TDD cycle log

| Phase | Who | Evidence | Result |
|-------|-----|----------|--------|
| **Iteration 1 (670 credit-line prototype)** | Members 4 & 5 | `member4-tdd-credit-score` (`59e4605`) & `member5-credit-score-updated` (`1c9ca1d`) | Red (68 failed) → Green (68 passed) → Refactor (68 passed); archived in `docs/member4/test-runs/` |
| **Red (transaction credit check)** | Member 5 | `2044501` — 13 policy cases + 3 controller tests against stub | 39 focused cases: 22 passed, 6 failures, 11 stub errors (`docs/member5/test-runs/red.png`) |
| **Green (transaction credit check)** | Member 5 | `38f4bf6` — implemented `CreditScoreChecker.isAllowed` & wired controller | 39 / 39 passed (`docs/member5/test-runs/green.png`) |
| **Refactor (shared rules)** | Member 5 | `29aa07f` — shared checker across `ClientController` & `TransactionProcessor` | 39 / 39 passed (`docs/member5/test-runs/refactor.png`) |
| **Red → Green (simulated loan)** | Member 5 | `9c44abd` → `27eab60` — `LoanCreditCheckTest` (13 cases) | Red (2 failures, 11 stub errors) → Green (52 / 52 focused passed; `docs/member5/test-runs/loan-*.png`) |
| **Final Integration, Boundary Expansion & Review** | Member 4 | Merged `main` (`ab86562`) + Member 5 (`9d296a0`), reconciled `ClientController` daily limit + credit check, expanded `CreditScoreCheckerTest` to 32 boundary/robustness cases | **343 / 343 full project tests pass** (0 failures, 0 errors, 0 skipped); **100% JaCoCo coverage** on `CreditScoreChecker` |

---

## 6. Member 4 Review Checklist (Updated Guidelines — Completed 2026-12-25)

- [x] **Full project suite passes:** `mvn clean test` with Temurin-17 runs **343 tests, 0 failures, 0 errors, 0 skipped** (including Member 1 Black-Box & Mutation, Member 2 White-Box & UI, Member 3 State & Integration — resolving `INT-BUG-05`, and Member 4/5 TDD).
- [x] **Account state precedence (R1):** `"Verified".equals(accountStatus)` rejects `Closed`, `Suspended`, `Unverified`, wrong-case `"verified"`, `""`, and `null` before score validation (`TDD-04`, `TDD-05`).
- [x] **Exact score range & exception message (R2):** `< 300` and `> 850` throw `IllegalArgumentException("Invalid credit score. Score must be between 300 and 850.")` on Verified accounts at both low and high amounts (`TDD-02`, `TDD-03`).
- [x] **Exact `$500` and `600` boundaries (R3, R4):** `amount <= 500.0` passes even at score `300` and `599`; `amount > 500.0` (`500.01`) fails at `599` and passes at `600` (`TDD-01`).
- [x] **Controller daily limit preserved alongside credit checks (R5):** Merged Member 2's cumulative `sentToday` `$1,000.00/day` tracking with Member 5's `isCreditDenied()` and `handleLoanCreditCheck()`.
- [x] **JaCoCo code coverage:** `CreditScoreChecker` achieves **100.0% instruction (28/28)**, **100.0% branch (10/10)**, and **100.0% line (5/5)** coverage; `ClientController` achieves **100.0% instruction (201/201)** and **100.0% line (48/48)** coverage.
- [x] **Boundary mutation spot-check:** Mutating every single boundary operator (`<= 500` → `< 500`, `>= 600` → `> 600`, `< 300` → `<= 300`, `> 850` → `>= 850`) is **killed** by `CreditScoreCheckerTest` (4 / 4 killed).

---

## 7. Verification Details (2026-12-25)

### JaCoCo Coverage Summary (Full Suite — 343 Tests)

| Class | Instructions | Branches | Lines |
|-------|--------------|----------|-------|
| `CreditScoreChecker` | **100.0%** (28 / 28) | **100.0%** (10 / 10) | **100.0%** (5 / 5) |
| `ClientController` | **100.0%** (201 / 201) | **92.1%** (35 / 38) | **100.0%** (48 / 48) |
| `TransactionProcessor` | **88.0%** (22 / 25) | **100.0%** (8 / 8) | **75.0%** (3 / 4; default constructor only) |

### Boundary Mutation Spot-Check on `CreditScoreChecker`

| Mutant | Original Condition | Mutated Condition | Tests Failed | Outcome |
|--------|--------------------|-------------------|-------------:|---------|
| M-TX1 | `amount <= LOW_VALUE_LIMIT` | `amount < LOW_VALUE_LIMIT` | 2 | **Killed** |
| M-TX2 | `creditScore >= HIGH_VALUE_MIN_SCORE` | `creditScore > HIGH_VALUE_MIN_SCORE` | 1 | **Killed** |
| M-TX3 | `creditScore < MIN_SCORE` | `creditScore <= MIN_SCORE` | 3 | **Killed** |
| M-TX4 | `creditScore > MAX_SCORE` | `creditScore >= MAX_SCORE` | 2 | **Killed** |

**Sign-off:** Approved and ready to merge into `main`.
