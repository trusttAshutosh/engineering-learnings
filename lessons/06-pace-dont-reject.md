# 6. Batch jobs: pace the work, do not reject it

**Learned from:** Ashutosh Kumar.

**Lab:** `java labs/PacedBatch.java`

## What goes wrong

A nightly job checks thousands of records against a partner that allows 20 calls per second. The job starts all of them at once and each asks a rate limiter for a permit with a time limit. The first ones get permits; the rest time out and fail.

Rows are read oldest first, so **the same newest rows fail on every run**. The job looks healthy and some records are never checked. Cheap threads (virtual threads, goroutines, promises) make this worse because nothing else holds the crowd back.

## What works

- Take the permit **before** handing out the work, on the one thread that reads rows, and **wait** for it. The reader slows down to the allowed rate.
- Run calls on a small **bounded pool with a bounded queue**. When it is full, let the caller run the task. That is back-pressure.
- Read in pages by key: `WHERE id > :lastId ORDER BY id LIMIT 500`. `OFFSET` gets slower with depth and skips rows when earlier rows leave the filter.
- If the previous run is still going, skip this trigger.
- Return from the trigger endpoint at once and work in the background, or the scheduler times out.
- Count success and failure per run and store the outcome per row. "Processed 5000" hides 3000 failures.

## Reject or wait?

| Caller | At the limit |
|---|---|
| A person waiting for a page | Reject quickly with a clear message |
| A batch job | Wait |
| A queue consumer | Slow down consumption |

## Limits

- An in-process limiter counts one process. Three servers at 20 per second make 60.
- An "already running" flag in memory has the same limit. Use a shared lock when there are several instances.
- Work out the duration: 36,000 rows at 20 per second take 30 minutes. Does that fit the schedule?

## Spot it in review

- A loop that submits every row to an async method.
- An unbounded queue, or `CompletableFuture.supplyAsync` without an executor.
- A batch whose log has no failure count.

## Recall

**Q:** Why did the same rows fail every night rather than random ones?
**A:** The order was fixed and the limit always cut at the same place, so the tail starved.

**Q:** What does caller-runs do when the pool is full?
**A:** The submitting thread runs the task itself, so it cannot submit more until it finishes. The producer slows down.

**Q:** Why page by last id rather than OFFSET?
**A:** It stays fast at depth, and it does not skip rows when processed rows drop out of the filter.
