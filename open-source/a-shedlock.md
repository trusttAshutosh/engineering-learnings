# A. ShedLock: a lock in one table row

**Problem.** Three servers have the same nightly job. Only one should run it.

**Fix.** Keep one row per job with a "locked until" time. The server that manages to update it runs the job.

> **Remember:** If the server crashes, its lock ends by itself.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The idea</summary>

Several servers have the same scheduled job and only one should run it. The table has one row per lock name, and **the name is the primary key**.

1. `INSERT` the row. If that works, you hold the lock.
2. Otherwise `UPDATE ... SET lock_until = :until WHERE name = :name AND lock_until <= :now`. One row updated means you hold it.
3. To release, set `lock_until` back to now.

This is the claim row from lesson 1, with a primary key to decide the first insert.

</details>

<details><summary>What to notice</summary>

- **No check-then-act.** The condition is inside the `UPDATE`. No code reads the row first.
- **A crash needs no cleanup.** The expiry is the cleanup.
- Two time limits: `lockAtMostFor` protects against a dead holder. `lockAtLeastFor` stops a very short job from running twice when server clocks differ.
- It remembers in memory which rows exist, to skip the insert, and **forgets again if the update throws**. A cache of "already done" needs a way back.
- The README says plainly what it is *not*: it is not a scheduler, it relies on synchronised clocks, and a job that outlives `lockAtMostFor` can run twice. Honest limits are part of good design.

</details>

<details><summary>Even experts get caught</summary>

[Issue 3683](https://github.com/lukas-krecan/ShedLock/issues/3683): with one database library, taking a lock could **commit the caller's own open transaction**. It was fixed in 7.10.0. Infrastructure code must not touch a transaction it did not start.

</details>

<details><summary>Try it</summary>

Write the two statements for your own `job_lock` table. Open two database sessions and run them at the same time.

</details>

<details><summary>Test yourself</summary>

**Q:** How does ShedLock take a lock when the row already exists?
**A:** A conditional UPDATE that matches only if lock_until is in the past. One updated row means the lock is yours.

**Q:** What is lockAtLeastFor for?
**A:** It keeps the lock for a minimum time, so that a very short job is not run again by a server whose clock is slightly different.

</details>

<details><summary>Who wrote it, and where to read the code</summary>

**Main author:** [Lukas Krecan](https://github.com/lukas-krecan) · **Builds on:** [lesson 1](../lessons/01-check-then-act.md), [lesson 5](../lessons/05-timeouts-retries-locks.md)

**Read:** [StorageBasedLockProvider](https://github.com/lukas-krecan/ShedLock/blob/85de00204bdd77d6260d0d438f6441e639ac668d/shedlock-core/src/main/java/net/javacrumbs/shedlock/support/StorageBasedLockProvider.java), then [SqlStatementsSource](https://github.com/lukas-krecan/ShedLock/blob/85de00204bdd77d6260d0d438f6441e639ac668d/providers/sql/shedlock-sql-support/src/main/java/net/javacrumbs/shedlock/provider/sql/SqlStatementsSource.java) (about 15 minutes)

</details>
