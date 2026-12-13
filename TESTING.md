# Testing guide: five new GitHub Actions features

Files in this package:

| File | Where it goes |
| --- | --- |
| `.github/workflows/build.yml` | Replace the existing file on branch `gh-java` |
| `.github/workflows/scheduled.yml` | Add to branch `main` (schedules only run from the default branch) |

Do not merge `gh-java` into `main`. `main` is the Salesforce project; only copy the one workflow file.

```bash
# 1. Update build.yml on gh-java
git checkout gh-java
# copy the new build.yml over .github/workflows/build.yml
git add .github/workflows/build.yml
git commit -m "Add environments, status checks, scoped token permissions"
git push origin gh-java

# 2. Add scheduled.yml to main
git checkout main && git pull
mkdir -p .github/workflows
# copy scheduled.yml into .github/workflows/
git add .github/workflows/scheduled.yml
git commit -m "Add scheduled checks workflow"
git push origin main
```

## One-time settings (before testing)

1. **Environments** (Settings > Environments > New environment)
   - `staging`: no rules. Optional: Deployment branches > Selected branches > `gh-java`.
   - `production`: tick **Required reviewers** and add yourself. Optional: **Wait timer** 1 minute; Deployment branches and tags > Selected > add a tag rule `v*`.
   - `github-pages`: make sure `gh-java` is allowed.
   - Required reviewers on a private repository need a paid GitHub plan. Public repositories have it on every plan.
2. **Token default** (Settings > Actions > General > Workflow permissions): choose **Read repository contents and packages permissions**.
3. Self-hosted runner online and `NEXUS_USER` / `NEXUS_PASS` secrets present (already done for the Nexus job).

## Test 1: Environments and protection rules

| Action | Expected |
| --- | --- |
| Push a commit to `gh-java` | `deploy-nexus` runs against **staging** with no approval. The repository sidebar shows Deployments. |
| `git tag v0.1.0` then `git push origin v0.1.0` | After `build`, the run pauses with **Review deployments** because `deploy-nexus` and `release` target **production**. Approve both in one dialog. With a wait timer set, the jobs also wait that long. |
| Click Reject instead of Approve | The jobs fail, no Nexus release and no GitHub Release are created. |

## Test 2 and 3: Status check functions (success, failure, always, cancelled)

The brief listed this item twice; it is implemented once, at step level and job level.

Run **Actions > CI/CD Pipeline > Run workflow**, tick **simulate_failure**.

| Item | Expected |
| --- | --- |
| Step `Simulate failure` | Fails on purpose |
| Step `Show failure details` (`failure()`) | Runs and prints the surefire report |
| Step `Upload test reports` (`always()`) | Runs, artifact `test-reports` exists |
| Steps `Upload JAR`, `Generate web page` (`success()`) | Skipped |
| Job `summary` (`always()`) | Runs, shows a results table in the run summary |
| Job `on-failure` (`failure()`) | Runs, annotation names the failed job `build` |

Other checks:

- Normal push without failures: `on-failure` is skipped, `summary` still runs.
- Start a run, then press **Cancel workflow** while `Build and test` is running: step `Report cancellation` (`cancelled()`) runs.

## Test 4: Scheduled cron jobs

Manual check first: **Actions > Scheduled checks > Run workflow** (works once the file is on `main`). Both `nightly-build` and `dependency-report` run and check out `gh-java`.

To see a real scheduled run quickly, edit `scheduled.yml` on `main` temporarily:

1. Change the cron `'30 2 * * 1-5'` to `'*/10 * * * *'`.
2. Change the same string in the `if:` of `nightly-build` to match. The job is picked by comparing `github.event.schedule` with the cron text, so both must be identical.
3. Wait up to about 15 minutes. Scheduled runs can start late. Then revert both lines.

Notes: cron times are UTC, the shortest interval is 5 minutes, and GitHub disables schedules in public repositories after 60 days without repository activity.

## Test 5: GITHUB_TOKEN permissions

Run **CI/CD Pipeline** manually, tick **demo_permissions**.

| Check | Expected |
| --- | --- |
| Step `Read repository contents` | Passes (job has `contents: read`) |
| Step `Try to create an issue` | The API returns 403 "Resource not accessible by integration"; the step prints "Blocked as expected" and passes |
| Job log > Set up job > GITHUB_TOKEN Permissions | Lists only `Contents: read` and `Metadata: read` |

To see the opposite, add `issues: write` under that job's `permissions:` and run again. The write now succeeds, so the step reports an error on purpose and an issue called "should-not-exist" is created; close or delete it afterwards.

Where each job's scope is set in `build.yml`: `build` has `contents: read`, `deploy-pages` has `pages: write` and `id-token: write`, `release` has `contents: write`, `summary` and `on-failure` have `permissions: {}` (no scopes).
