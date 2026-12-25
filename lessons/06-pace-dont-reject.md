# 6. Slow down, do not drop

**Problem.** A partner allows 20 calls per second. A nightly job sends thousands at once. Most are refused, and the same rows fail every night.

**Fix.** Let the job wait for its turn before it starts each call.

> **Remember:** A person should get a quick "no". A job should wait.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem in detail</summary>

A nightly job checks thousands of records against a partner that allows 20 calls per second. The job starts all of them at once and each asks a rate limiter for a permit with a time limit. The first ones get permits; the rest time out and fail.

Rows are read oldest first, so **the same newest rows fail on every run**. The job looks healthy and some records are never checked. Cheap threads (virtual threads, goroutines, promises) make this worse because nothing else holds the crowd back.

</details>

<details><summary>The fix in detail</summary>

- Take the permit **before** handing out the work, on the one thread that reads rows, and **wait** for it. The reader slows down to the allowed rate.
- Run calls on a small **bounded pool with a bounded queue**. When it is full, let the caller run the task. That is back-pressure.
- Read in pages by key: `WHERE id > :lastId ORDER BY id LIMIT 500`. `OFFSET` gets slower with depth and skips rows when earlier rows leave the filter.
- If the previous run is still going, skip this trigger.
- Return from the trigger endpoint at once and work in the background, or the scheduler times out.
- Count success and failure per run and store the outcome per row. "Processed 5000" hides 3000 failures.

</details>

<details><summary>Reject or wait?</summary>

| Caller | At the limit |
|---|---|
| A person waiting for a page | Reject quickly with a clear message |
| A batch job | Wait |
| A queue consumer | Slow down consumption |

</details>

<details><summary>When this is not enough</summary>

- An in-process limiter counts one process. Three servers at 20 per second make 60.
- An "already running" flag in memory has the same limit. Use a shared lock when there are several instances.
- Work out the duration: 36,000 rows at 20 per second take 30 minutes. Does that fit the schedule?

</details>

<details><summary>How to spot it in a code review</summary>

- A loop that submits every row to an async method.
- An unbounded queue, or `CompletableFuture.supplyAsync` without an executor.
- A batch whose log has no failure count.

</details>

<details><summary>Test yourself</summary>

**Q:** Why did the same rows fail every night rather than random ones?
**A:** The order was fixed and the limit always cut at the same place, so the tail starved.

**Q:** What does caller-runs do when the pool is full?
**A:** The submitting thread runs the task itself, so it cannot submit more until it finishes. The producer slows down.

**Q:** Why page by last id rather than OFFSET?
**A:** It stays fast at depth, and it does not skip rows when processed rows drop out of the filter.

</details>

**Run it:** `java labs/PacedBatch.java`

**Learned from:** Ashutosh Kumar.
