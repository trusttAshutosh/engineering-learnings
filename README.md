# Engineering learnings

What a group of backend engineers learned from building and repairing real systems, written down for **anyone**: a new developer, an experienced one, or someone preparing for an interview. You need no knowledge of the systems the lessons came from.

Every lesson says what goes wrong, what works, where the fix stops working, how to spot the problem in review, and gives questions to test yourself. The examples use invented orders and customers. The code is mostly Java and SQL, but the ideas apply to any language.

## Where to begin

| You are... | Read |
|---|---|
| New to backend work | [21](lessons/21-unknown-outcome.md), [13](lessons/13-n-plus-one.md), [8](lessons/08-object-level-authorization.md), [31](lessons/31-old-copies.md), [27](lessons/27-silent-failures.md) |
| Experienced, with little time | [2](lessons/02-self-inflicted-lock-wait.md), [22](lessons/22-releasing-locks.md), [28](lessons/28-short-transactions.md), [24](lessons/24-cache-is-not-truth.md), then the [open-source studies](open-source/README.md) |
| Preparing for an interview | [1](lessons/01-check-then-act.md), [4](lessons/04-idempotency.md), [5](lessons/05-timeouts-retries-locks.md), and design pages [D3](design/d03-state-machines.md), [D4](design/d04-ledgers.md), [D7](design/d07-message-consumers.md) |
| Reviewing a change | The [review checklist](review-checklist.md) |
| Looking for a bug right now | The table of symptoms below |
| Unsure about a word | The [glossary](glossary.md) |
| Back after a while | [What's new](whats-new.md) |

## Symptoms

| What you see | Look at |
|---|---|
| Something was paid, sent or created twice | [1](lessons/01-check-then-act.md), [4](lessons/04-idempotency.md), [21](lessons/21-unknown-outcome.md), [22](lessons/22-releasing-locks.md), [38](lessons/38-matching-payments.md) |
| "Lock wait timeout" | [2](lessons/02-self-inflicted-lock-wait.md), [28](lessons/28-short-transactions.md), [26](lessons/26-hot-rows.md) |
| A saved value is empty or old again | [31](lessons/31-old-copies.md), [24](lessons/24-cache-is-not-truth.md) |
| One user sees another user's data | [23](lessons/23-hidden-shared-state.md), [8](lessons/08-object-level-authorization.md), [19](lessons/19-cache-and-context.md) |
| A job did nothing, and nobody noticed | [27](lessons/27-silent-failures.md), [7](lessons/07-work-that-must-finish.md) |
| A job skips some rows | [25](lessons/25-reading-many-rows.md), [32](lessons/32-bulk-work.md) |
| Fine in the test, slow with real data | [13](lessons/13-n-plus-one.md), [25](lessons/25-reading-many-rows.md), [26](lessons/26-hot-rows.md) |
| "Transaction rolled back", with no cause in the log | [27](lessons/27-silent-failures.md) |
| Broken after an upgrade | [29](lessons/29-names-and-ids.md), [19](lessons/19-cache-and-context.md) |
| The service does not start in one environment | [36](lessons/36-scripts-on-a-clean-database.md), [16](lessons/16-schema-migrations.md) |
| A fix has disappeared | [18](lessons/18-merges-and-releases.md) |
| An upload loaded wrong data | [34](lessons/34-files-made-by-people.md), [30](lessons/30-replacing-data.md) |

## All lessons

Lesson numbers never change, so the list has gaps.

Pages marked with a lab have a small program that shows the bug and then the fix. It needs only Java 21 or later, for example `java labs/ClaimRace.java`.

| # | Lesson | Lab |
|---|---|---|
| | **Two things at the same time** | |
| 1 | [Check-then-act: two requests, one winner](lessons/01-check-then-act.md) | [ClaimRace](labs/ClaimRace.java) |
| 2 | [Blocking on your own lock](lessons/02-self-inflicted-lock-wait.md) |  |
| 3 | [Terminal states must be protected](lessons/03-terminal-states.md) |  |
| 4 | [Idempotency: the second call must be harmless](lessons/04-idempotency.md) |  |
| 22 | [Letting go of a lock safely](lessons/22-releasing-locks.md) | [SafeRelease](labs/SafeRelease.java) |
| 26 | [Hot rows and counters](lessons/26-hot-rows.md) |  |
| 31 | [Do not write back an old copy](lessons/31-old-copies.md) | [StaleSave](labs/StaleSave.java) |
| | **Talking to other systems** | |
| 5 | [Timeouts, retries and locks are one budget](lessons/05-timeouts-retries-locks.md) | [RetryBudget](labs/RetryBudget.java) |
| 21 | [A timeout is not a failure](lessons/21-unknown-outcome.md) |  |
| 28 | [Short transactions around slow calls](lessons/28-short-transactions.md) |  |
| 33 | [What to do now, later, and only after the commit](lessons/33-after-commit.md) |  |
| 17 | [Working with systems you do not control](lessons/17-integrating-with-partners.md) |  |
| 29 | [Names and ids between systems](lessons/29-names-and-ids.md) |  |
| 38 | [One deposit, one order](lessons/38-matching-payments.md) | [OneDeposit](labs/OneDeposit.java) |
| | **Jobs and large amounts of data** | |
| 6 | [Batch jobs: pace the work, do not reject it](lessons/06-pace-dont-reject.md) | [PacedBatch](labs/PacedBatch.java) |
| 7 | [Background work that must eventually finish](lessons/07-work-that-must-finish.md) |  |
| 25 | [Reading very many rows](lessons/25-reading-many-rows.md) | [KeysetPaging](labs/KeysetPaging.java) |
| 32 | [Many items, one honest answer](lessons/32-bulk-work.md) |  |
| 13 | [N+1 queries](lessons/13-n-plus-one.md) | [NPlusOne](labs/NPlusOne.java) |
| 20 | [Assigning work fairly](lessons/20-fair-assignment.md) | [FairAssign](labs/FairAssign.java) |
| | **Memory, caches and shared state** | |
| 19 | [Things that do not travel: cached objects and thread context](lessons/19-cache-and-context.md) |  |
| 23 | [Hidden shared state](lessons/23-hidden-shared-state.md) |  |
| 24 | [A cache is not the truth](lessons/24-cache-is-not-truth.md) |  |
| | **Security and privacy** | |
| 8 | ["Logged in" is not "allowed to see this one"](lessons/08-object-level-authorization.md) |  |
| 9 | [Injection when parameters are not enough](lessons/09-injection.md) |  |
| 10 | [Encryption that fails closed, and tokens you cannot leak](lessons/10-encryption-and-tokens.md) | [SealedField](labs/SealedField.java) |
| 12 | [Which IP address is the client's?](lessons/12-client-ip.md) | [ClientIp](labs/ClientIp.java) |
| | **Files and input** | |
| 14 | [A request body is a stream you can read once](lessons/14-request-bodies.md) | [BodyOnce](labs/BodyOnce.java) |
| 15 | [Files from users](lessons/15-untrusted-files.md) |  |
| 34 | [Files made by people](lessons/34-files-made-by-people.md) |  |
| 30 | [Replacing data from a file](lessons/30-replacing-data.md) |  |
| | **Changing and running systems** | |
| 16 | [Schema migrations](lessons/16-schema-migrations.md) |  |
| 36 | [Database scripts on a clean database](lessons/36-scripts-on-a-clean-database.md) |  |
| 18 | [Code gets lost in merges](lessons/18-merges-and-releases.md) |  |
| 27 | [Failures that leave no trace](lessons/27-silent-failures.md) |  |
| 37 | [One rule, one place](lessons/37-one-rule-one-place.md) |  |

## Design and architecture

[Eleven design pages](design/README.md): request pipelines, stored workflows, state machines, ledgers, approvals, multi-tenancy, messaging, scheduled jobs, plugins, gradual replacement, and how to make decisions. Labs: [ResumableWorkflow](labs/ResumableWorkflow.java), [DoubleEntry](labs/DoubleEntry.java).

## Open-source studies

[Eleven studies](open-source/README.md) of how well-known projects (Spring, HikariCP, Kafka, the AWS SDK and others) solve the same problems. Labs: [RetryStorm](labs/RetryStorm.java), [PoolDeadlock](labs/PoolDeadlock.java).

## How to make it stick

1. Read **one** lesson and close it.
2. Explain it aloud in a minute, as if to a colleague.
3. Run its lab, then do the `TRY` at the bottom. Predict the result first.
4. A few days later run `python quiz.py`. It asks about what you missed or have not seen for longest.
5. Once a week, read one good fix by someone you work with: first the message, then the change. Ask what they decided *not* to do.

## Who it comes from

Each page names the people whose work it was learned from. [All contributors](CONTRIBUTORS.md).

## What belongs here

A lesson earns its place if it would help in a different company with a different stack. Improving a page is better than adding one. A new page has the same parts as the others, two or more questions, honest limits, and a "Learned from" line. No employer code, product names, ticket numbers or data.
