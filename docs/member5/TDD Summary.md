# Section E — Client Credit Score Check

Farah Hussein, Member 5

## Requirements

Sections 4 and 7 of the Software Testing Term Project Guidelines define the check for withdrawal, transfer, and loan requests. The check takes an integer credit score, a requested amount, and the account status.

- Reject Closed and Suspended accounts before checking the score. Unverified accounts are also restricted by the account lifecycle rules.
- For Verified accounts, scores below 300 or above 850 throw `IllegalArgumentException` with the required range message.
- With a valid score, amounts up to $500 pass the credit check. Amounts above $500 require a score of 600 or higher.
- A low score on an otherwise eligible high-value withdrawal or transfer returns the required denial message before changing either balance.

The shared checker can evaluate a loan request using the same inputs. The current project has Java withdrawal and transfer handlers. It has no loan handler or backend connection from the standalone HTML pages.

## TDD evidence

**Red (`2044501`).** Added 13 policy cases and three controller tests. The focused run executed 39 cases. It had 22 passes, six assertion failures, and 11 stub errors.

![Red Maven run](test-runs/red.png)

**Green (`38f4bf6`).** Implemented the policy and called it before executing withdrawals and transfers. All 39 focused tests passed.

![Green Maven run](test-runs/green.png)

**Refactor (`29aa07f`).** Named the policy boundaries, shared the controller guard, and made `TransactionProcessor` use the same checker. All 39 focused tests passed again.

![Refactor Maven run](test-runs/refactor.png)

## Full project verification

`mvn clean test` on `29aa07f` ran **265 tests**. **255 passed**, **10 failed**, and none had errors or were skipped. The 10 remaining failures also appeared on `main` at `7b967ec`. They cover account-state UI and integration behavior. The baseline failure in `TransactionProcessorTest.lowScoreGetsDenialMessage` now passes.

![Full Maven run](test-runs/full.png)

[Open the Word report](<TDD Report.docx>)
