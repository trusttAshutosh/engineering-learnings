# 7. Background work that must eventually finish

**Learned from:** Ashutosh Kumar.

## What goes wrong

After closing a case, a document must reach a partner. The code sends it asynchronously and forgets it. Then:

- the process restarts and the queued upload is lost;
- the upload runs **before** the main transaction commits, and that transaction rolls back;
- the upload succeeds but the "uploaded" flag is never saved;
- a broken document is retried for ever.

## What works: the outbox pattern

1. In the **same transaction** as the business change, write a row: `document, status=QUEUED`.
2. **After commit**, try the call. Never hold a transaction open during a network call; a slow partner would tie up your connections.
3. Save the outcome in its **own new transaction**: `UPLOADED` or `FAILED`.
4. A scheduled job picks up `FAILED` rows, and also `QUEUED` rows older than some minutes. Those are the ones lost in a restart.
5. Count attempts. After a limit, set `ABANDONED` and log an error so that a person looks.

```text
QUEUED -> UPLOADED
QUEUED -> FAILED -> (retry) -> UPLOADED
                            -> ABANDONED after N attempts
```

## The subtle one

An "after commit" hook runs while the finished transaction is still attached to the thread. A save that *joins* the current transaction there may never be committed. It usually works, because the upload runs on another thread, and fails only when the pool is full and the caller runs it. Use a new transaction explicitly.

## Limits

- Delivery is **at least once**. A crash between the call and saving the outcome causes a repeat, so the receiver must tolerate it ([lesson 4](04-idempotency.md)).
- Measure row age with the database clock if the database wrote the timestamp. Two clocks or time zones make fresh rows look old.

## Spot it in review

- `@Async` or fire-and-forget for something the business relies on.
- A network call inside a transaction.
- A retry job with no maximum, or one that ignores rows stuck in the first state.

## Recall

**Q:** Why write the QUEUED row in the business transaction?
**A:** Then both exist or neither does. The change can never commit without a record of the work it still owes.

**Q:** Why must the retry job look at old QUEUED rows as well as FAILED ones?
**A:** If the process died before the attempt, nothing marked the row FAILED. It would wait for ever.
