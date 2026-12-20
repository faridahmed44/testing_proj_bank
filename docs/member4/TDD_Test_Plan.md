# Section E – TDD: "Client Credit Score Check"

**Owner (tests, plan, stub):** Member 4 **Implementation (green/refactor):** Member 5
**Files:**
- Stub: `src/main/java/org/example/CreditScoreChecker.java`
- Support types: `CreditRating.java`, `CreditCheckResult.java`, `Account.getStatus()` (new getter)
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
| TDD-13 | R3 | Verified → Suspended → Verified → Closed, 750 | true → false → true → false | state-based |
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
| **Red** | Member 4 | Ran the full suite against the stub (every method throws `UnsupportedOperationException`) | **68 / 68 credit tests fail**, the 16 existing Account/TransactionProcessor tests still pass |
| Red check | Member 4 | Ran the tests against a throwaway reference implementation (not committed) to make sure every test can pass | 84 / 84 pass, so the tests are consistent with each other |
| **Green** | Member 5 | Implement `CreditScoreChecker` until all 68 pass | *to fill in: screenshot of the green run* |
| **Refactor** | Member 5 | Clean up (e.g. one band table, no duplicate checks) and re-run | *to fill in* |
| Review | Member 4 | Checklist in section 6 | *to fill in* |

> Add screenshots of the red run (IntelliJ: right-click `CreditScoreCheckerTest` → Run) and of the green run here for the final report.

## 6. Review checklist (Member 4 runs this after Member 5 implements)

- [ ] All 84 tests pass (`mvn test` or IntelliJ "Run all tests").
- [ ] No test was changed to make the implementation pass. If a test changed, the reason is written down here.
- [ ] Threshold uses `>= 670`, not `> 670` (TDD-05/06 catch this).
- [ ] Band edges use `<` / `<=` correctly at 579/580, 669/670, 739/740, 799/800 (TDD-03).
- [ ] Status compared with `"Verified".equals(status)` so a null status is safe (TDD-10).
- [ ] Money formatted with `Locale.US`. Otherwise a machine with Arabic or a comma-decimal locale prints `1000,00` and TDD-18–20 fail.
- [ ] `checkCredit` never throws (TDD-23/24).
- [ ] No change to balance or status (TDD-26).
- [ ] Optional: run Member 1's mutation idea on the new code (e.g. change `>=` to `>`) and confirm a test fails.

## 7. Open points

1. Score range 300–850 and the limits are **our own design choices**, because the brief only names the feature. Confirm with the instructor if needed.
2. `Account.getStatus()` was added (a read-only getter, does not change behavior). Member 3 should keep it if they rework the state model.
3. Once Member 3 adds real state transitions (`verify()`, `suspend()`, `appeal()`, `close()`), TDD-13 can switch from `setStatus(...)` to those methods.
