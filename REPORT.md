\# CI/CD Pipeline Report (`order-app`)



\- \*\*Branch:\*\* `ci/setup-and-evidence`

\- \*\*Workflow:\*\* `.github/workflows/ci.yml` (`unit-tests` -> `api-tests` -> `ui-tests`)

\- \*\*Latest Run Status:\*\* Success (total duration: 25s on re-run)



\## Questions \& Answers



\### 1. Which defect did you find first, and which test exposed it? What was the fix?

In the current CI run on `ci/setup-and-evidence`, the first blocker encountered was in the `api-tests` job during `Checkout code` (`exit code 128`, failure to connect to `github.com` on port 443), rather than a functional application bug. No separate application defect was exposed by the placeholder test commands in `ci.yml`. The fix for the pipeline blocker was re-running the failed job (`Re-run failed jobs` / `Re-run all jobs`) once the runner network recovered.



\### 2. Which of the three levels gave you feedback fastest? Which was slowest? Give the times you saw.

In the latest run shown in GitHub Actions, `api-tests` and `ui-tests` gave the fastest feedback at \*\*7s\*\* each, while `unit-tests` was the slowest at \*\*51s\*\* (overall run summary reported \*\*25s\*\* after re-run).



\### 3. Why do the UI tests run last, and what would happen to the pipeline time if you reversed the order?

UI tests run last because they are the most expensive and slowest feedback layer and depend on lower layers being healthy first. Reversing the order would waste runner time and delay feedback whenever unit or API logic is broken, while keeping total sequential execution time roughly the same (or slightly higher if failed UI runs still pay full setup/teardown overhead before catching basic failures).



\### 4. What did you have to change in the tests so they could run on the pipeline and not only on your machine?

The workflow was moved into `.github/workflows/ci.yml` using GitHub-hosted `ubuntu-latest` runners, `actions/checkout@v4`, and `actions/setup-node@v4` (Node 20) with `needs:` dependencies so execution does not rely on local Windows/PowerShell state or manual Notepad edits.



\### 5. One test that was flaky or failed for a reason you did not expect. What caused it?

`api-tests` failed unexpectedly during `Checkout code` with `fatal: unable to access 'https://github.com/amalzd1996-ux/order-app/': Failed to connect to github.com port 443` (`exit code 128`). The cause was a transient runner/network connectivity failure to GitHub during repository checkout, confirmed when re-running passed all three jobs (`unit-tests`, `api-tests`, `ui-tests`).

