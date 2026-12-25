# Member 3 — State-Based Testing

Baseline: main commit b5bb7d8. Tests follow the written account transition list and state descriptions in Section 3.

## Results

| Suite | Total | Passed | Failed | Errors |
| --- | ---: | ---: | ---: | ---: |
| AccountLifecycleTest | 41 | 41 | 0 | 0 |
| AccountStateUITest | 36 | 36 | 0 | 0 |
| Total | 77 | 77 | 0 | 0 |

The Java tests cover state/event combinations, unknown events, transaction access and balance preservation. Browser tests cover admin actions, audit entries, dashboard access and suspension across tabs.

## Expected transition matrix

| Current state | Event | Guard | Target |
| --- | --- | --- | --- |
| Initial | Register | Valid onboarding data | Unverified |
| Unverified | AdminVerify | KYC verified by admin | Verified |
| Unverified | AdminReject | Invalid documents or timeout | Closed |
| Verified | Violation | Suspicious activity or fraud | Suspended |
| Verified | AdminClose | Client request or compliance closure | Closed |
| Suspended | Appeal | Appeal submitted and fee paid | Verified |
| Suspended | AdminClose | Unresolved violation or permanent ban | Closed |
| Any state | Other invalid event | No matching transition | Unchanged |

The Java tests also cover Verify and AdminAction. AdminAction is treated as a closure alias, including from Unverified. The written transition list does not specify that alias. Registration is represented by constructing an Unverified account. KYC and appeal fees have no separate inputs in the tested APIs.

## Previous findings

- SB-01: The Closed account setter now preserves Closed. The regression test passes.
- SB-02: The dashboard and transfer pages now use stored status instead of the URL status. All six restricted-state regression cases pass.
- BL-03: The supplied sample allowed a Suspended deposit. The current Java Account rejects it.

## Execution

```powershell
mvn test "-Djacoco.skip=true" "-Dtest=AccountLifecycleTest,AccountStateUITest"
```

The local run used a temporary Java loopback compatibility workaround for Selenium. JaCoCo was skipped. No production files were changed for the test run.
