Member 1 execution evidence

- mutation-run.txt is produced by: python3 member1/tools/run_mutation_checks.py
- The Member 1 JUnit classes are designed for the existing Maven/JUnit 5 setup.
- In the preparation environment used to create this handoff, Maven was not installed.
  The JUnit test methods were therefore checked with a local JUnit-compatible runner,
  not the official Maven Surefire/JUnit engine. Run the Maven command on the team machine
  before submission and keep the Surefire output as the official run evidence.
