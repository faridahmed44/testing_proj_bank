# White-box and UI testing report: Banking system

*25 December 2026 · faridaH*

## Scope

The system is a simplified banking application for the CSE341 / CSE338 / CSE225 term project (Fall 2026, Dr Islam El-Maddah). It has four Java classes (`Account`, `AccountService`, `ClientController`, `TransactionProcessor`) and four HTML pages (login, dashboard, transfer, admin).

This report covers white-box testing, JaCoCo coverage, control flow graphs and UI testing. Tools: JUnit 5, Selenium 4.54.0 and JaCoCo on Java 17.

## White-box testing

69 JUnit cases test the four classes. Deposit and withdrawal cases start from a $1,000 balance.

| Test class and method | Cases | Inputs | Expected result | Coverage target |
|---|---|---|---|---|
| AccountTest: deposit | 7 | 100; 0, -100, Infinity; Unverified, Suspended, Closed | Only 100 on Verified succeeds (balance 1100) | D1 true and false |
| AccountTest: withdraw | 10 | 400, 1000, 0.01; 1000.01, 0, -50, NaN; three restricted states | Valid amounts up to the balance succeed; others leave 1000 | D2, D3 |
| AccountTest: transfer | 10 | 1000, 1000.01, 2500, 0, NaN; restricted source or target; null or same target | Only the valid $1,000 transfer moves money | D4 to D7 |
| AccountTest: updateStatus | 15 | Each trigger from legal and illegal states; unknown trigger | Legal moves change state; others do not | Every switch case and guard |
| AccountTest: setStatus and account number | 1 | Set Closed | Status and number returned | Setter and getters |
| AccountServiceTest | 3 | Found, missing and empty list | Account or null; true or false | Loop zero and several times |
| ClientControllerTest | 6 | Deposit, withdrawal, transfer, missing account, limit 1000 and 1000.01 | Matching success or failure message | All three handlers |
| TransactionProcessorTest: transaction rules | 12 | Status, amount against balance, scores 599, 600, 700 at 500 to 501 | Restricted states rejected; score below 600 rejected above 500 | Status, amount and threshold decisions |
| TransactionProcessorTest: creditScoreRange | 5 | Scores 299, 300, 850, 851; Suspended with 299 | 299 and 851 throw IllegalArgumentException; Suspended returns false | Range check and its order |


### Defects found

**TransactionProcessor.** The original method let Suspended and Unverified accounts through, ignored the balance, accepted NaN and did not check that the credit score was between 300 and 850. It now rejects restricted states and invalid amounts, and throws `IllegalArgumentException` for a score outside the range.

**Account.setStatus.** A Closed account could be reopened by calling `setStatus`. Closed is now terminal, and `AccountLifecycleTest` (41 cases, all passing, run separately from the 69 above) checks this.

## JaCoCo coverage

Measured on 25 December 2026. JaCoCo's own pages round the totals down to 98% branches and 99% instructions.

| Class | Instructions covered | Branches covered |
|---|---|---|
| Account | 201 / 201 (100%) | 51 / 51 (100%) |
| AccountService | 59 / 59 (100%) | 8 / 8 (100%) |
| ClientController | 150 / 150 (100%) | 23 / 24 (95%) |
| TransactionProcessor | 41 / 44 (93%) | 16 / 16 (100%) |
| **Total** | **451 / 454 (99.3%)** | **98 / 99 (99.0%)** |


The one missed branch is in `ClientController.creditDenied` (5 of 6 covered). The only unexecuted instructions are the default constructor of `TransactionProcessor`.

## Control flow graphs

Cyclomatic complexity is V(G) = E - N + 2. The per-condition value splits compound conditions. Constructors, getters, `setCreditScore` and `addAccount` have no branches, so V(G) = 1.

### Account.deposit

V(G) = 2 (4 per condition)

```mermaid
flowchart TD
    n1["1. D1: not Verified OR amount not finite OR amount <= 0?"]
    n2["2. return false"]
    n3["3. balance += amount"]
    n4["4. return true"]
    n5["5. Exit"]
    n1 -->|T| n2
    n1 -->|F| n3
    n3 --> n4
    n2 --> n5
    n4 --> n5
```


### Account.withdraw

V(G) = 3 (5 per condition)

```mermaid
flowchart TD
    n1["1. D2: not Verified OR amount not finite OR amount <= 0?"]
    n2["2. D3: amount > balance?"]
    n3["3. return false"]
    n4["4. return false"]
    n5["5. balance -= amount"]
    n6["6. return true"]
    n7["7. Exit"]
    n1 -->|T| n3
    n1 -->|F| n2
    n2 -->|T| n4
    n2 -->|F| n5
    n5 --> n6
    n3 --> n7
    n4 --> n7
    n6 --> n7
```


### Account.transfer

V(G) = 5 (9 per condition)

```mermaid
flowchart TD
    n1["1. D4: status not Verified?"]
    n2["2. return false"]
    n3["3. D5: amount not finite OR <= 0 OR > limit OR > balance?"]
    n4["4. return false"]
    n5["5. D6: target null OR target == this?"]
    n6["6. return false"]
    n7["7. D7: target.deposit(amount) fails?"]
    n8["8. return false"]
    n9["9. this.balance -= amount"]
    n10["10. return true"]
    n11["11. Exit"]
    n1 -->|T| n2
    n1 -->|F| n3
    n3 -->|T| n4
    n3 -->|F| n5
    n5 -->|T| n6
    n5 -->|F| n7
    n7 -->|T| n8
    n7 -->|F| n9
    n9 --> n10
    n2 --> n11
    n4 --> n11
    n6 --> n11
    n8 --> n11
    n10 --> n11
```


### Account.updateStatus

V(G) = 12 (13 per condition)

```mermaid
flowchart TD
    n1["1. switch (trigger)?"]
    n2["2. Unverified?"]
    n3["3. status = Verified"]
    n4["4. Unverified?"]
    n5["5. status = Closed"]
    n6["6. Verified?"]
    n7["7. status = Suspended"]
    n8["8. Verified OR Suspended?"]
    n9["9. status = Closed"]
    n10["10. Suspended?"]
    n11["11. status = Verified"]
    n12["12. status = Closed"]
    n13["13. break (no change)"]
    n14["14. Exit"]
    n1 -->|Verify/AdminVerify| n2
    n1 -->|AdminReject| n4
    n1 -->|Violation| n6
    n1 -->|AdminClose| n8
    n1 -->|Appeal| n10
    n1 -->|AdminAction| n12
    n1 -->|default| n13
    n2 -->|T| n3
    n2 -->|F| n14
    n4 -->|T| n5
    n4 -->|F| n14
    n6 -->|T| n7
    n6 -->|F| n14
    n8 -->|T| n9
    n8 -->|F| n14
    n10 -->|T| n11
    n10 -->|F| n14
    n3 --> n14
    n5 --> n14
    n7 --> n14
    n9 --> n14
    n11 --> n14
    n12 --> n14
    n13 --> n14
```


### Account.setStatus

V(G) = 4 - 4 + 2 = 2

```mermaid
flowchart TD
    n1["1. status is Closed?"]
    n2["2. return (no change)"]
    n3["3. this.status = status"]
    n4["4. Exit"]
    n1 -->|T| n2
    n1 -->|F| n3
    n2 --> n4
    n3 --> n4
```


### AccountService.findAccount

V(G) = 3

```mermaid
flowchart TD
    n1["1. more accounts?"]
    n2["2. accountNumber matches?"]
    n3["3. return acc"]
    n4["4. return null"]
    n5["5. Exit"]
    n1 -->|T| n2
    n1 -->|F| n4
    n2 -->|T| n3
    n2 -->|F| n1
    n3 --> n5
    n4 --> n5
```


### AccountService.processDeposit

V(G) = 2

```mermaid
flowchart TD
    n1["1. acc = findAccount(...)"]
    n2["2. acc == null?"]
    n3["3. return false"]
    n4["4. return acc.deposit(amount)"]
    n5["5. Exit"]
    n1 --> n2
    n2 -->|T| n3
    n2 -->|F| n4
    n3 --> n5
    n4 --> n5
```


### AccountService.processWithdrawal

V(G) = 2

```mermaid
flowchart TD
    n1["1. acc = findAccount(...)"]
    n2["2. acc == null?"]
    n3["3. return false"]
    n4["4. return acc.withdraw(amount)"]
    n5["5. Exit"]
    n1 --> n2
    n2 -->|T| n3
    n2 -->|F| n4
    n3 --> n5
    n4 --> n5
```


### ClientController.handleDeposit

V(G) = 3

```mermaid
flowchart TD
    n1["1. account not found?"]
    n2["2. return 'Deposit failed: Account not found'"]
    n3["3. success = processDeposit(...)"]
    n4["4. success?"]
    n5["5. return 'Deposit successful'"]
    n6["6. return 'Deposit failed: ...'"]
    n7["7. Exit"]
    n1 -->|T| n2
    n1 -->|F| n3
    n3 --> n4
    n4 -->|T| n5
    n4 -->|F| n6
    n2 --> n7
    n5 --> n7
    n6 --> n7
```


### ClientController.handleWithdrawal

V(G) = 11 - 9 + 2 = 4

```mermaid
flowchart TD
    n1["1. account not found?"]
    n2["2. return 'Withdrawal failed: Account not found'"]
    n3["3. creditDenied(account, amount)?"]
    n4["4. return CREDIT_DENIED"]
    n5["5. success = processWithdrawal(...)"]
    n6["6. success?"]
    n7["7. return 'Withdrawal successful'"]
    n8["8. return 'Withdrawal failed: ...'"]
    n9["9. Exit"]
    n1 -->|T| n2
    n1 -->|F| n3
    n3 -->|T| n4
    n3 -->|F| n5
    n5 --> n6
    n6 -->|T| n7
    n6 -->|F| n8
    n2 --> n9
    n4 --> n9
    n7 --> n9
    n8 --> n9
```


### ClientController.handleTransfer

V(G) = 12 - 10 + 2 = 4 (5 per condition)

```mermaid
flowchart TD
    n1["1. source = findAccount(src), target = findAccount(dst)"]
    n2["2. source == null OR target == null?"]
    n3["3. return 'Account not found'"]
    n4["4. creditDenied(source, amount)?"]
    n5["5. return CREDIT_DENIED"]
    n6["6. compute remaining daily limit; success = source.transfer(...)"]
    n7["7. success?"]
    n8["8. add amount to today's total; return 'Transfer successful'"]
    n9["9. return 'Transfer failed: ...'"]
    n10["10. Exit"]
    n1 --> n2
    n2 -->|T| n3
    n2 -->|F| n4
    n4 -->|T| n5
    n4 -->|F| n6
    n6 --> n7
    n7 -->|T| n8
    n7 -->|F| n9
    n3 --> n10
    n5 --> n10
    n8 --> n10
    n9 --> n10
```


### ClientController.creditDenied

V(G) = 4 - 4 + 2 = 2 (4 per condition)

```mermaid
flowchart TD
    n1["1. status is Verified AND creditScore < 600 AND amount > 500?"]
    n2["2. return true"]
    n3["3. return false"]
    n4["4. Exit"]
    n1 -->|T| n2
    n1 -->|F| n3
    n2 --> n4
    n3 --> n4
```


### TransactionProcessor.validateTransactionMetrics

V(G) = 13 - 10 + 2 = 5 (9 per condition)

```mermaid
flowchart TD
    n1["1. D1: status not Verified?"]
    n2["2. return false"]
    n3["3. D2: creditScore < 300 OR > 850?"]
    n4["4. throw IllegalArgumentException"]
    n5["5. D3: amount not finite OR <= 0 OR > balance?"]
    n6["6. return false"]
    n7["7. D4: creditScore >= 600 OR amount <= 500?"]
    n8["8. return true"]
    n9["9. return false"]
    n10["10. Exit"]
    n1 -->|T| n2
    n1 -->|F| n3
    n3 -->|T| n4
    n3 -->|F| n5
    n5 -->|T| n6
    n5 -->|F| n7
    n7 -->|T| n8
    n7 -->|F| n9
    n2 --> n10
    n4 --> n10
    n6 --> n10
    n8 --> n10
    n9 --> n10
```


## UI testing

I led the UI testing, using Selenium to drive the login, dashboard, transfer and admin pages in Chrome through 64 test cases.

The cases check what a user sees and can do: error messages for invalid input, boundary values such as password lengths and the $1,000 transfer limit, button states and status colours for each account state, and balance changes after each transaction. They also cover forced clicks on disabled buttons, the statement, admin state changes and the audit log. A shared base class opens each page and clears saved browser data after every test, so one case cannot affect the next.

| Page and test class | Cases | What is checked | Expected result |
|---|---|---|---|
| Login: LoginUITest | 14 | Blank and malformed ID, password length 3, 4, 8, 9, special characters, role, masking, Clear | Specified error message, or routing to the right dashboard |
| Dashboard: DashboardUITest | 26 | Fields, read-only, buttons and colour by state, invalid amounts, overdraft, statement, forced click | Restricted states cannot transact; balance changes only for valid input |
| Transfer: TransferUITest | 18 | Amounts -5, 0, 1000.01, over balance; bad, restricted or same target; daily limit; Back | Failure message, or a $1,000 or smaller transfer succeeds |
| Admin: AdminUITest | 6 | Valid transitions, audit log, closed account, suspension locking the dashboard | State and log update; illegal actions disabled |


### Screenshots

Taken from the pages after the 25 December fixes.

**Login rejects a blank Client ID**

![Login rejects a blank Client ID](images/login-blank-id.png)

**Deposit of $200 succeeds**

![Deposit of $200 succeeds](images/deposit-success.png)

**Balance and statement remain after a refresh**

![Balance and statement remain after a refresh](images/balance-after-refresh.png)

**Overdraft is rejected**

![Overdraft is rejected](images/overdraft-rejected.png)

**A 400-digit amount is rejected**

![A 400-digit amount is rejected](images/huge-amount-rejected.png)

**Suspended stays locked despite status=Verified in the URL**

![Suspended stays locked despite status=Verified in the URL](images/suspended-url-bypass.png)

**Closed account: transactions disabled**

![Closed account: transactions disabled](images/closed-disabled.png)

**Valid transfer of $100**

![Valid transfer of $100](images/transfer-success.png)

**Recipient is credited $100**

![Recipient is credited $100](images/recipient-credited.png)

**$600 then $401 is over the daily limit**

![$600 then $401 is over the daily limit](images/daily-limit.png)

**Transfer to a Closed account is rejected**

![Transfer to a Closed account is rejected](images/closed-target.png)

**Admin suspends an account; audit log updates**

![Admin suspends an account; audit log updates](images/admin-audit-log.png)

## UI bug list

| Defect | Fix |
|---|---|
| transfer.html accepted nonexistent, Closed and other non-verified targets | Targets are checked; `badTargetIsRejected` covers four of them |
| The dashboard balance reset after a refresh | Balance is saved in the browser |
| A transfer debited the sender but did not credit the recipient | Both accounts are updated |
| A status value in the URL unlocked restricted accounts | Dashboard and transfer pages ignore it |
| A 400-digit deposit produced an infinite balance | Non-finite amounts are rejected |


## Java defects fixed on 25 December

`ClientController` checked the $1,000 limit per transfer instead of per day, and did not apply the credit rule (score below 600, amount above $500) to withdrawals and transfers. It now does both.

## Retest status

`DashboardUITest` and `TransferUITest` now select restricted accounts by ID instead of the status URL value. The main fixes were checked with a separate browser script and a small Java program. JaCoCo was rerun on 25 December. The full Selenium suite has not yet been rerun.

## Conclusion

My work covered three areas: white-box testing of the four Java classes, control flow graphs for their methods, and leading the UI testing of the four pages. On 25 December JaCoCo measured 98 of 99 branches covered. The 64 Selenium cases still need to be rerun against the 25 December fixes.