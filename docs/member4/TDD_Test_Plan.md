# Section E – TDD: "Client Credit Score Check"

**Owner (tests, plan, stub):** Member 4 **Implementation (green/refactor):** Member 5
**Files:**
- Stub: `src/main/java/org/example/CreditScoreChecker.java`
- Support types: `CreditRating.java`, `CreditCheckResult.java`, and the existing `Account.getStatus()` getter
- Tests (written first): `src/test/java/org/example/CreditScoreCheckerTest.java`

---

## 1. Feature description

Before the bank offers a client a credit line, the system checks the client's credit score
and account state. The check returns a rating band, a yes/no decision, a credit limit and a
message that the Client Dashboard shows in its notification box.

## 2. Requirements (expected behavior)

| ID | Requirement |
|----|-------------|
| R1 | A valid credit score is an integer in **[300, 850]**. Anything else is invalid. |
| R2 | `classify(score)` maps a valid score to a band: **300–579 POOR, 580–669 FAIR, 670–739 GOOD, 740–799 VERY_GOOD, 800–850 EXCELLENT**. An invalid score throws `IllegalArgumentException`. |
| R3 | `isEligibleForCredit(account, score)` is `true` only if the status is exactly `"Verified"` **and** score ≥ **670**. A null account or invalid score throws `IllegalArgumentException`. A null or unknown status means not eligible (no `NullPointerException`). |
| R4 | `getCreditLimit(account, score)`: **0** if not eligible, otherwise **GOOD 1000.00, VERY_GOOD 5000.00, EXCELLENT 10000.00**. The balance has no effect on the limit. |
| R5 | `checkCredit(account, score)` **never throws**. It returns a `CreditCheckResult` and checks run in this order:<br>1. null account → `Credit check failed: no account`<br>2. invalid score → `Credit check failed: score must be between 300 and 850`<br>3. status ≠ Verified → `Credit denied: account is <status>`<br>4. score < 670 → `Credit denied: score <score> is below 670`<br>5. otherwise → `Credit approved (<RATING>): limit <limit>`, e.g. `Credit approved (GOOD): limit 1000.00` (2 decimals, `Locale.US`) |
| R6 | A credit check never changes the account balance or status. |

**Link to the state diagram:** only *Verified* accounts can get credit. *Unverified*, *Suspended* and *Closed* accounts are always denied, which matches the "state-dependent feature access" rule in the brief.

## 3. Test design

### 3.1 Equivalence partitions (score)

| Partition | Range | Expected |
|-----------|-------|----------|
| EP1 invalid low | < 300 | invalid / exception |
| EP2 POOR | 300–579 | POOR, denied |
| EP3 FAIR | 580–669 | FAIR, denied |
| EP4 GOOD | 670–739 | GOOD, approved 1000 |
| EP5 VERY_GOOD | 740–799 | VERY_GOOD, approved 5000 |
| EP6 EXCELLENT | 800–850 | EXCELLENT, approved 10000 |
| EP7 invalid high | > 850 | invalid / exception |

### 3.2 Boundary values

`299 | 300, 579 | 580, 669 | 670, 739 | 740, 799 | 800, 850 | 851`, plus the extremes `Integer.MIN_VALUE` and `Integer.MAX_VALUE`.

### 3.3 Partitions for account status

`Verified` (only valid one), `Unverified`, `Suspended`, `Closed`, wrong case `"verified"`, empty `""`, `null` status, `null` account.

## 4. Test cases

| Test ID | Requirement | Input (status, score) | Expected result | Technique |
|---------|-------------|-----------------------|-----------------|-----------|
| TDD-01 | R1 | 300, 301, 575, 849, 850 | `isValidScore` = true | BVA |
| TDD-02 | R1 | MIN_INT, −1, 0, 299, 851, 1000, MAX_INT | `isValidScore` = false | BVA / EP |
| TDD-03 | R2 | 300, 450, 579, 580, 669, 670, 739, 740, 799, 800, 850 | correct band at every edge | BVA |
| TDD-04 | R2 | −50, 0, 299, 851, 999 | `IllegalArgumentException` | EP |
| TDD-05 | R3 | Verified, 670 | eligible | BVA (threshold) |
| TDD-06 | R3 | Verified, 669 | not eligible | BVA (threshold − 1) |
| TDD-07 | R3 | Verified, 850 | eligible | BVA |
| TDD-08 | R3 | Verified, 300 | not eligible | BVA |
| TDD-09 | R3 | Unverified / Suspended / Closed / "verified" / "" , 850 | not eligible | EP (state) |
| TDD-10 | R3 | null status, 850 | not eligible, no NPE | robustness |
| TDD-11 | R3 | null account | `IllegalArgumentException` | robustness |
| TDD-12 | R3 | Verified, 299 / 851 | `IllegalArgumentException` | BVA |
| TDD-13 | R3 | Verified → Suspended → Verified → Closed using `Violation`, `Appeal`, and `AdminAction`, score 750 | true → false → true → false | state-based |
| TDD-14 | R4 | Verified, 300/669/670/739/740/799/800/850 | 0/0/1000/1000/5000/5000/10000/10000 | BVA |
| TDD-15 | R4 | Unverified / Suspended / Closed, 850 | 0 | EP (state) |
| TDD-16 | R4 | Verified, 760, balance 0 vs 1 000 000 | 5000 both times | independence |
| TDD-17 | R4 | null account / score 900 | `IllegalArgumentException` | robustness |
| TDD-18 | R5 | Verified, 700 | approved, GOOD, 1000, `Credit approved (GOOD): limit 1000.00` | EP |
| TDD-19 | R5 | Verified, 740 | approved, VERY_GOOD, `... limit 5000.00` | BVA |
| TDD-20 | R5 | Verified, 850 | approved, EXCELLENT, `... limit 10000.00` | BVA |
| TDD-21 | R5 | Verified, 669 | denied, FAIR, `Credit denied: score 669 is below 670` | BVA |
| TDD-22 | R5 | Suspended / Closed / Unverified, 800 | denied, `Credit denied: account is <status>` | EP (state) |
| TDD-23 | R5 | Verified, 299 / 851 / −1 | no exception, rating null, `Credit check failed: score must be ...` | robustness |
| TDD-24 | R5 | null account, 700 | no exception, `Credit check failed: no account` | robustness |
| TDD-25 | R5 | Suspended, 900 | invalid-score message comes first | check order |
| TDD-26 | R6 | Verified, balance 1234.56, 800 | balance and status unchanged | side effects |

Because of parameterized tests, the 26 IDs above expand to **68 JUnit executions**.

## 5. TDD cycle log

| Phase | Who | Evidence | Result |
|-------|-----|----------|--------|
| **Baseline** | Member 5 | Ran the updated `main` at `8dbe664` | 92 passed |
| **Red** | Member 5 | Ran Member 4's adapted tests against the stub in `e67d1cf` | 92 passed, 13 failures and 55 errors from the credit-score stub |
| **Green** | Member 5 | Ran the suite with the checker implemented in `4980d91` | 160 passed |
| **Refactor** | Member 5 | Reran the suite with shared rating and limit rules in `a0859b5` | 160 passed |
| **Review** | Member 4 | Audited Member 5's diff (`1c9ca1d`), ran full suite on combined `main` (`faad0c2`) + Member 5, checked JaCoCo coverage & boundary mutations | **68 / 68 credit-score tests pass** (301/312 overall; 11 pre-existing Member 3 defect tests). 3/3 boundary mutants killed. **Approved** |

Screenshots of the Maven results for all three phases are embedded in section 8.

## 6. Review checklist (Member 4 runs this after Member 5 implements)

- [x] All 68 credit-score tests pass (`mvn test -Dtest=CreditScoreCheckerTest` → 68/68; full combined suite `mvn clean test` on `main` `faad0c2` + Member 5 → 301/312 pass, with only the 11 documented Member 3 defect-tracking failures).
- [x] The Green and Refactor runs use the same tests as the adapted Red run. Audited `git diff origin/member4-tdd-credit-score..origin/member5-credit-score-updated -- CreditScoreCheckerTest.java`: only two justified fixture updates were made — passing `"ACC-001"` to the updated 3-argument `Account` constructor and switching TDD-13 to `Account.updateStatus("Violation"/"Appeal"/"AdminAction")` (as originally requested in open point #3). Zero assertions or expected outputs were altered.
- [x] Threshold uses `>= 670`, not `> 670` (`CreditScoreChecker.java` lines 45 & 71; verified by TDD-05/06).
- [x] Band edges use `<` correctly at 580, 670, 740, 800 (`classifyValidScore`, lines 81–95; verified by TDD-03).
- [x] Status is compared using `VERIFIED_STATUS.equals(status)` so a `null` status never throws `NullPointerException` (lines 45 & 68; verified by TDD-10).
- [x] Money is formatted with `Locale.US` (`String.format(Locale.US, "Credit approved (%s): limit %.2f", rating, limit)`, line 77; verified by TDD-18–20).
- [x] `checkCredit` never throws on `null` account, `null` status, or out-of-range scores (lines 57–79; verified by TDD-23/24/25).
- [x] No change to account balance or status (only calls `account.getStatus()`; verified by TDD-26).
- [x] Optional mutation spot-check completed: 3/3 boundary mutations on `CreditScoreChecker` were killed by `CreditScoreCheckerTest` (see Section 9).

## 7. Open points

1. Score range 300–850 and the limits are **our own design choices**, because the brief only names the feature. Confirm with the instructor if needed.

## 8. Member 5 TDD Summary

I restarted the credit-score work from the updated `main` at `8dbe664`. I brought in Member 4's stub and tests, added account numbers to the test fixtures for the new `Account` constructor, and changed TDD-13 to call the real status transitions through `Account.updateStatus()`. The test assertions stayed the same.

**Red.** All 92 tests on the updated `main` passed. With the stub restored, those 92 still passed and all 68 credit-score tests failed as expected. Maven reported 13 assertion failures for the wrong exception type and 55 errors where the stub's `UnsupportedOperationException` reached the test directly.

![Red Maven run showing 160 tests, 13 failures, and 55 errors from the stub](test-runs/red.png)

**Green.** I reapplied the checker implementation on the new base. It validates scores from 300 through 850, assigns a rating, and approves only a Verified account with a score of at least 670. The result includes the decision, limit, and message, and the checker only reads account state. All 160 tests passed, including the existing Selenium UI tests.

![Green Maven run showing all 160 tests passed](test-runs/green.png)

**Refactor.** I shared the rating and limit rules across the public methods and had the approval flow reuse the rating and account status it already read. The same 160 tests passed again with `mvn clean test`.

![Refactor Maven run showing all 160 tests still passed](test-runs/refactor.png)

**What I learned.** Using the real transition API let the eligibility test cover the current account lifecycle. The boundary tests for 669 and 670 and the validation-order test kept the credit rules and messages stable through the refactor.

### Verification against the updated main branch

I ran `mvn clean test` on `main` at `faad0c2` and on a temporary combination of that commit with the Member 5 branch at `a26e7b6`.

- **Main baseline** — 244 tests ran, with 233 passed and 11 failed.
- **Main with Member 5** — 312 tests ran, with 301 passed and 11 failed. All 68 credit-score tests passed.

Both runs had zero test errors and zero skipped tests. The same 11 cases failed in both runs. They are recorded in [Member 3's state-based findings](https://github.com/faridahmed44/testing_proj_bank/blob/faad0c2/docs/member-3-state-findings.md) and [integration findings](https://github.com/faridahmed44/testing_proj_bank/blob/faad0c2/docs/member-3-integration-findings.md). The screenshots above document the original Red, Green, and Refactor runs on the earlier baseline (`8dbe664`).

## 9. Member 4 Final Review Sign-Off (2026-12-24)

**Reviewed branch:** `origin/member5-credit-score-updated` (`1c9ca1d`) merged with `main` (`faad0c2`).

1. **Test integrity audit:** Confirmed via `git diff` that `CreditRating.java` and `CreditCheckResult.java` are untouched, and `CreditScoreCheckerTest.java` only adapted constructors (`"ACC-001"`) and TDD-13 (`updateStatus`) for the updated `Account` class. All 26 test IDs (68 runs) and all assertions remain identical to the original red-phase suite.
2. **Execution verification:**
   - Isolated TDD run (`mvn test -Dtest=CreditScoreCheckerTest`): **68 / 68 passed**, 0 failures, 0 errors.
   - Combined full project run (`mvn clean test`): **312 tests run, 301 passed, 11 failed** (the exact 11 Member 3 defect-tracking tests that also fail on `main`).
3. **Code coverage (JaCoCo on `CreditScoreCheckerTest`):**
   - `CreditScoreChecker`: **98.9%** instructions (176/178), **97.2%** branches (35/36), **97.5%** lines (39/40). The single uncovered line/branch is the defensive `default: return 0.0;` in private `limitForRating()`, which is unreachable because `POOR`/`FAIR` scores are already filtered out before calling it.
   - `CreditRating`: **100%** instructions (33/33) and lines (6/6).
   - `CreditCheckResult`: **90.9%** lines (10/11 — only `toString()` is unused by tests).
4. **Boundary mutation spot-check:**
   - `score >= APPROVAL_THRESHOLD` → `score > APPROVAL_THRESHOLD` → **Killed** (2 tests failed: TDD-05, TDD-14).
   - `score <= MAX_SCORE` → `score < MAX_SCORE` → **Killed** (14 tests failed).
   - `score < FAIR_MIN_SCORE` → `score <= FAIR_MIN_SCORE` → **Killed** (1 test failed: TDD-03 at 580).

**Sign-off:** Approved for merge into `main` together with the updated `docs/member4/UI_Bug_List.md`.
