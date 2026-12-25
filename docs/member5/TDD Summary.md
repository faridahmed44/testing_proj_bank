# Section E — Client Credit Score Check

Farah Hussein, Member 5

## Requirements

Sections 4 and 7 of the Software Testing Term Project Guidelines define the check for withdrawal, transfer, and loan requests. The check takes an integer credit score, a requested amount, and the account status.

- Reject Closed and Suspended accounts before checking the score. Unverified accounts are also restricted by the account lifecycle rules.
- For Verified accounts, scores below 300 or above 850 throw `IllegalArgumentException` with the required range message.
- With a valid score, amounts up to $500 pass the credit check. Amounts above $500 require a score of 600 or higher.
- A low score on an otherwise eligible high-value withdrawal or transfer returns the required denial message before changing either balance.

The Java controller applies the shared checker to withdrawals, transfers, and simulated loan credit decisions. The standalone HTML pages have no Java backend connection.

## TDD evidence

**Red (`2044501`).** Added 13 policy cases and three controller tests. The focused run executed 39 cases. It had 22 passes, six assertion failures, and 11 stub errors.

![Red Maven run](test-runs/red.png)

**Green (`38f4bf6`).** Implemented the policy and called it before executing withdrawals and transfers. All 39 focused tests passed.

![Green Maven run](test-runs/green.png)

**Refactor (`29aa07f`).** Named the policy boundaries, shared the controller guard, and made `TransactionProcessor` use the same checker. All 39 focused tests passed again.

![Refactor Maven run](test-runs/refactor.png)

## Transaction verification before adding the loan simulation

`mvn clean test` on `29aa07f` ran **265 tests**. **255 passed**, **10 failed**, and none had errors or were skipped. The 10 remaining failures also appeared on `main` at `7b967ec`. They cover account-state UI and integration behavior. The baseline failure in `TransactionProcessorTest.lowScoreGetsDenialMessage` now passes.

![Full Maven run](test-runs/full.png)

## Simulated loan request and latest verification

The loan controller checks the stored status and score against the requested amount. The 13 new cases cover the 599/600 and $500/$500.01 boundaries, invalid input, restricted accounts, missing accounts, and balance preservation. The simulation makes a credit decision without disbursing funds.

**Red (`9c44abd`)** — 13 cases executed, with two assertion failures and 11 stub errors.

![Loan Red Maven run](test-runs/loan-red.png)

**Green (`27eab60`)** — All 13 loan tests and all 52 focused tests passed.

![Loan Green Maven run](test-runs/loan-green.png)

**Latest full suite** — 278 executed, 268 passed, and the same 10 pre-existing account-state UI and integration cases failed. There were zero errors and zero skipped tests.

![Full Maven run after adding the loan simulation](test-runs/loan-full.png)

[Open the Word report](<TDD Report.docx>)
