# Engineering learnings

Mistakes that backend engineers make again and again, and how to avoid them. Learned from real work, for anyone.

**Read only the right-hand column. It takes about five minutes, and you will know most of what is here.** If a line surprises you, click it. You get the problem and the fix in a few short sentences.

**Only have one minute?** Remember these five:

1. [No answer means "I don't know", not "no".](lessons/21-unknown-outcome.md)
2. [Checking first is not enough. Let the database pick the winner.](lessons/01-check-then-act.md)
3. [Saving the whole object also saves its old values.](lessons/31-old-copies.md)
4. [Ask two questions: who are you, and is this yours?](lessons/08-object-level-authorization.md)
5. [Silence is not success.](lessons/27-silent-failures.md)

<!-- lessons -->

### Two things at the same time

| Lesson | Remember |
|---|---|
| [Two requests, one winner](lessons/01-check-then-act.md) | Checking first is not enough. Let the database pick the winner. |
| [Waiting for yourself](lessons/02-self-inflicted-lock-wait.md) | MySQL gave up after 50 seconds? Look for a lock. |
| [Finished means finished](lessons/03-terminal-states.md) | A finished order stays finished. |
| [The second call must do no harm](lessons/04-idempotency.md) | People and programs repeat requests. The second one must change nothing. |
| [Remove only your own lock](lessons/22-releasing-locks.md) | Before you delete a lock, check that it is still yours. |
| [Everybody wants the same row](lessons/26-hot-rows.md) | If many wait for one row, use it less often. |
| [Do not save an old copy](lessons/31-old-copies.md) | Saving the whole object also saves its old values. |

### Talking to other systems

| Lesson | Remember |
|---|---|
| [Every wait needs a limit](lessons/05-timeouts-retries-locks.md) | Limit each try, and the total time of all tries. |
| [A timeout is not a failure](lessons/21-unknown-outcome.md) | No answer means "I don't know", not "no". |
| [Do not hold a lock while you wait](lessons/28-short-transactions.md) | Never call another system while a transaction is open. |
| [Tell others after you save](lessons/33-after-commit.md) | Save first. Tell others second. |
| [Partners will surprise you](lessons/17-integrating-with-partners.md) | If you do not understand a reply, never treat it as success. |
| [One id, one use](lessons/29-names-and-ids.md) | An id with two uses will fail at one of them. |
| [One deposit, one order](lessons/38-matching-payments.md) | One payment pays for one order, never two. |

### Jobs and lots of data

| Lesson | Remember |
|---|---|
| [Slow down, do not drop](lessons/06-pace-dont-reject.md) | A person should get a quick "no". A job should wait. |
| [Work that must not get lost](lessons/07-work-that-must-finish.md) | If it must happen, write it down first. |
| [Reading very many rows](lessons/25-reading-many-rows.md) | Ask for "after id 500", not for "page 6". |
| [Many items, one honest answer](lessons/32-bulk-work.md) | Done + failed + skipped must equal the total. |
| [One query, not one per row](lessons/13-n-plus-one.md) | A query inside a loop is slow with real data. |
| [Sharing work fairly](lessons/20-fair-assignment.md) | Give each task to the least busy person, and count again. |

### Memory and caches

| Lesson | Remember |
|---|---|
| [A new thread forgets the user](lessons/19-cache-and-context.md) | Give the user's id to every new thread yourself. |
| [One object, many users](lessons/23-hidden-shared-state.md) | If everybody shares it, nothing personal belongs in it. |
| [A cache can be wrong](lessons/24-cache-is-not-truth.md) | A cache is a copy, and copies get old. |

### Security

| Lesson | Remember |
|---|---|
| [Login is not permission](lessons/08-object-level-authorization.md) | Ask two questions: who are you, and is this yours? |
| [When user text becomes a command](lessons/09-injection.md) | Never build commands from user text. |
| [If encryption fails, stop](lessons/10-encryption-and-tokens.md) | If you cannot encrypt it, do not save it. |
| [Which IP address is the customer's?](lessons/12-client-ip.md) | Users can fake the IP address they send. |

### Files and input

| Lesson | Remember |
|---|---|
| [A request body can be read once](lessons/14-request-bodies.md) | After one read, the body is empty. |
| [Do not trust an uploaded file](lessons/15-untrusted-files.md) | Do the cheap checks first, and stop at the first problem. |
| [People change their files](lessons/34-files-made-by-people.md) | A file that is almost right loads wrong data. |
| [Read first, delete later](lessons/30-replacing-data.md) | Never destroy the old before you hold the new. |

### Changing and running a system

| Lesson | Remember |
|---|---|
| [Changing a live database](lessons/16-schema-migrations.md) | Old and new code must both work during a release. |
| [Test on an empty database](lessons/36-scripts-on-a-clean-database.md) | Your own database may hide the bug. |
| [A merge can lose code](lessons/18-merges-and-releases.md) | Git compares lines. It does not understand code. |
| [Failures nobody sees](lessons/27-silent-failures.md) | Silence is not success. |
| [One rule, one place](lessons/37-one-rule-one-place.md) | If all copies must change together, keep only one. |

<!-- /lessons -->

## More, if you want it

<details><summary><b>Something is broken right now.</b> What do you see?</summary>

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

</details>

<details><summary><b>How to design larger systems</b> (11 pages)</summary>

<!-- design -->

| Page | Remember |
|---|---|
| [Request pipelines](design/d01-request-pipelines.md) | Write the common steps once, and every API gets them. |
| [Stored workflows](design/d02-stored-workflows.md) | Progress in memory is lost. Progress in a table is not. |
| [State machines](design/d03-state-machines.md) | List the allowed status changes. Refuse all others. |
| [Moving money](design/d04-ledgers.md) | Every plus needs a minus. |
| [A second person approves](design/d05-maker-checker.md) | The one who asks must not be the one who approves. |
| [Many customers, one system](design/d06-multi-tenancy.md) | Never guess which customer it is. |
| [Reading messages safely](design/d07-message-consumers.md) | Someone must own the list of failed messages. |
| [Scheduled jobs](design/d08-scheduled-work.md) | Started is not done. Wait for the job to report. |
| [Keep partners outside](design/d09-ports-and-plugins.md) | Your core should not know any partner's name. |
| [Replacing an old system](design/d10-gradual-replacement.md) | Before you replace it, learn what it did well. |
| [Making decisions](design/d11-decisions.md) | Write down why, or someone will undo it. |

<!-- /design -->

</details>

<details><summary><b>How famous open-source projects do it</b> (11 pages)</summary>

<!-- studies -->

| Page | Remember |
|---|---|
| [ShedLock: a lock in one table row](open-source/a-shedlock.md) | If the server crashes, its lock ends by itself. |
| [HikariCP: small pools are faster](open-source/b-hikaricp.md) | More workers do not help when the machine is full. |
| [Resilience4j: counting without locks](open-source/c-resilience4j.md) | Check and save in one step. If someone was faster, try again. |
| [AWS SDK: retries with a limit](open-source/d-aws-sdk-retries.md) | Retries help with small problems and worsen big ones. |
| [Spring: after the commit](open-source/e-spring-transactions.md) | After a commit, new data needs a new transaction. |
| [Spring: copying a request body](open-source/f-spring-body-caching.md) | Check what a class really promises. |
| [Tink: hard to use wrongly](open-source/g-tink.md) | Make the right way easy and the wrong way hard. |
| [Micrometer: put the old value back](open-source/h-context-propagation.md) | Changed something for a moment? Put the old value back. |
| [Explain your change](open-source/i-how-they-work.md) | If you cannot explain why, you do not understand it yet. |
| [Kafka: spotting a repeat](open-source/j-kafka.md) | A repeat deserves the same answer, not an error. |
| [Temporal: code that survives a crash](open-source/k-temporal.md) | After a crash, saved steps do not run again. |

<!-- /studies -->

</details>

<details><summary><b>How to remember it</b></summary>

- Read one page a day, not ten.
- Say it aloud in your own words.
- Many pages have a small program that shows the bug and the fix. Example: `java labs/ClaimRace.java` (Java 21 or later).
- `python quiz.py` asks you five questions and repeats the ones you missed.

</details>

[Questions for a code review](review-checklist.md) · [Word list](glossary.md) · [What's new](whats-new.md) · [Who we learned from](CONTRIBUTORS.md)
