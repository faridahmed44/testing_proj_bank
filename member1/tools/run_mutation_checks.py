#!/usr/bin/env python3
"""Run the seven Member 1 mutation checks against the original and six mutants.

A mutant is counted as killed only when it compiles successfully and the
selected test case fails. A compilation error is reported as INVALID, not killed.
"""
from pathlib import Path
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parents[2]
MEMBER = ROOT / "member1"
ORIGINAL = ROOT / "src/main/java/org/example/Account.java"
HARNESS = MEMBER / "tools/MutationHarness.java"
MUTANTS = MEMBER / "mutants"

CASES = {
    "M1_zero_deposit_boundary": "TC2",
    "M2_deposit_status_guard": "TC3",
    "M3_deposit_balance_update": "TC1",
    "M4_withdraw_status_guard": "TC7",
    "M5_withdraw_exact_balance_boundary": "TC5",
    "M6_withdraw_balance_update": "TC4",
}


def run(command):
    return subprocess.run(command, text=True, capture_output=True)


def compile_and_run(account_file, selected):
    with tempfile.TemporaryDirectory(prefix="member1_mutant_") as temp_name:
        temp = Path(temp_name)
        classes = temp / "classes"
        classes.mkdir()

        compile_result = run([
            "javac", "-d", str(classes), str(account_file), str(HARNESS)
        ])
        if compile_result.returncode != 0:
            return "INVALID", compile_result.stdout, compile_result.stderr

        test_result = run([
            "java", "-cp", str(classes), "org.example.MutationHarness", selected
        ])
        if test_result.returncode == 0:
            return "PASS", test_result.stdout, test_result.stderr
        return "FAIL", test_result.stdout, test_result.stderr


def main():
    original_status, out, err = compile_and_run(ORIGINAL, "ALL")
    print(f"ORIGINAL BASELINE: {original_status}")
    print((out + err).strip())
    if original_status != "PASS":
        print("The original implementation must pass before mutation results are valid.")
        return 1

    killed = 0
    invalid = 0
    for mutant_name, test_case in CASES.items():
        mutant_file = MUTANTS / mutant_name / "Account.java"
        status, out, err = compile_and_run(mutant_file, test_case)
        if status == "FAIL":
            killed += 1
            details = (err or out).strip().splitlines()
            reason = next((line.strip() for line in details if "AssertionError:" in line), "Assertion failed")
            print(f"{mutant_name}: KILLED by {test_case} - {reason}")
        elif status == "PASS":
            print(f"{mutant_name}: SURVIVED (not detected by {test_case})")
        else:
            invalid += 1
            print(f"{mutant_name}: INVALID (compilation failed)")
            print((out + err).strip())

    denominator = len(CASES)
    score = killed / denominator * 100
    print(f"\nKILLED: {killed}/{denominator}")
    print(f"INVALID: {invalid}")
    print(f"MUTATION SCORE: {killed}/{denominator} = {score:.1f}%")
    return 0 if killed == denominator and invalid == 0 else 2


if __name__ == "__main__":
    raise SystemExit(main())
