# Member 1 - Notes from the Latest Team Snapshot

These notes refer to `testing_proj_final.zip` supplied for this review.

1. `ClientController` now keeps cumulative daily transfer totals in `sentToday`, keyed by account number and date. Member 3's integration notes say the cumulative daily-limit regression passes. Do not repeat the older claim that the Java controller has no daily-limit enforcement.
2. The transfer rejection message is built using `"$" + dailyTransferLimit`, so the current output is `$1000.0`. The project guideline specifies `$1,000.00`. The Member 1 test checks rejection and balance preservation, not the exact text.
3. Member 3's latest integration notes report an open credit-score range issue in `ClientController` for withdrawals/transfers. That finding is outside Member 1's assigned work; coordinate with Member 3 rather than changing their code.
4. The shared `AccountTest.java` overlaps with some deposit/withdrawal/transfer cases. The Member 1 test classes are named separately to show ownership. Ask the team before removing or merging another member's tests.
