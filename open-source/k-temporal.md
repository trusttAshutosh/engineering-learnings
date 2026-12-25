# K. Temporal: code that survives a crash

**Problem.** A process takes 30 days. The server crashes on day 12.

**Fix.** Save the result of every step. After a crash, run again and reuse the saved results.

> **Remember:** After a crash, saved steps do not run again.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The idea</summary>

You write a long process as ordinary code: call a service, wait 30 days, call another. If the server dies on day 12, it continues.

It works through **event sourcing**. Every step is added to a history. After a crash the code runs again from the start, but for steps already in the history it receives the **stored result** and does not repeat the work.

</details>

<details><summary>What to notice</summary>

- **One rule follows from this.** Workflow code must be *deterministic*: no clock, no random numbers, no network. Such things belong in *activities*, whose results are stored.
- **Activities must be idempotent, or not be retried.** The documents say so openly. Even a leading engine cannot remove the gap from D2.
- **History and summary.** The history is the truth. A "mutable state" row is kept as a summary, because replaying for each request would be slow. A ledger does the same with entries and balance ([D4](../design/d04-ledgers.md)).
- **The outbox again.** State and "task to send" are saved in one database transaction, and a separate process delivers the task. This is lesson 7 at the heart of a famous system.
- **Sharding.** Workflows are divided among a fixed number of shards, each with one owner at a time. The number cannot be changed later: a decision to think about on day one.
- **Fencing.** Each shard owner has a rising number, as in [study J](j-kafka.md).

</details>

<details><summary>The skill: read architecture documents</summary>

They begin with **requirements**, then **decisions**, then parts. They name what makes the problem hard (scale, consistency, latency) and what the page leaves out. Use this order for your own design documents.

</details>

<details><summary>Try it</summary>

Take a process at work that spans days. Write it as ten lines of code, as if nothing could fail. Then mark each line: workflow or activity?

</details>

<details><summary>Test yourself</summary>

**Q:** How does Temporal continue a workflow after a crash?
**A:** It runs the code again and supplies the stored results of finished steps from the history, so they are not repeated.

**Q:** Why must workflow code not read the clock directly?
**A:** On replay it would get another value and might take a different path from the one in the history.

**Q:** How does it keep saved state and queued tasks consistent?
**A:** Both are written in one database transaction, and a separate process delivers the tasks: the transactional outbox.

</details>

<details><summary>Who wrote it, and where to read the code</summary>

**People to follow on these documents:** [stephanos](https://github.com/stephanos), [alexshtin](https://github.com/alexshtin), [bergundy](https://github.com/bergundy) · **Builds on:** [D2](../design/d02-stored-workflows.md), [lesson 7](../lessons/07-work-that-must-finish.md)

**Read:** the [architecture overview](https://github.com/temporalio/temporal/blob/3d5633b060526deb3c357ed5158a7518b1004c45/docs/architecture/README.md), then *Consistency guarantees* in [History Service](https://github.com/temporalio/temporal/blob/3d5633b060526deb3c357ed5158a7518b1004c45/docs/architecture/history-service.md). The server is written in Go, but these pages need no Go.

</details>
