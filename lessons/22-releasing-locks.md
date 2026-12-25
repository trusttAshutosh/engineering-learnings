# 22. Letting go of a lock safely

**Learned from:** Deepankar Sarkar (releasing by token, taking over dead runs, bounded lock waits); Nitesh Kumar (refusing a payment when the lock cannot be taken).

**Lab:** `java labs/SafeRelease.java` · **Builds on:** [lesson 1](01-check-then-act.md), [study A](../open-source/a-shedlock.md)

## What goes wrong

Job A takes a lock for 60 seconds and works for 70. At second 60 the lock expires and job B takes it. At second 70 job A finishes and deletes "the lock": **B's lock**. Now C starts beside B.

## What works

**Put your own random token in the lock**, and delete it only if the token is still there, in **one atomic step**:

```lua
if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end
```

"Read, compare, then delete" as separate calls has the same bug in a smaller window.

**The same rule for database rows.** A run is finished only by its own id:

```sql
UPDATE job SET status='DONE' WHERE id=? AND run_id=? AND status='STARTED'
```

Zero rows means someone else took over. Log it and stop.

**Taking over a dead run** must be one step as well. Setting it to `FAILED` first and starting afterwards leaves a gap in which another server starts too. Better: keep `STARTED`, give it a new start time and clear the old run id. The late answer from the dead run then matches nothing.

**Limit how long you wait.** Set a few seconds for lock waits. If a claim cannot get its lock, answer "already in progress" rather than hanging for a minute.

**Lock little.** Find the row with a plain read, then update it **by primary key**. A locking search through a poor index also waits for rows that have nothing to do with you.

**Decide what happens if the lock service is down.** For payments, refuse (*fail closed*). For a rate limiter, let it through (*fail open*). Write the choice down.

## Limits

A token protects the lock, not the work. Job A was still running without a lock for ten seconds. For that you need a lock longer than the work, renewal, or fencing ([study J](../open-source/j-kafka.md)).

## Spot it in review

- `finally { cache.remove(lockKey); }` without a token.
- The lock's value is a constant such as `"IN_PROGRESS"`.
- `save(entity)` to finish a run, with no condition on the run id.

## Recall

**Q:** Why must a lock hold a random token?
**A:** So that a holder whose lock has expired cannot delete the lock of the next holder.

**Q:** Why is read, compare, delete in three calls still unsafe?
**A:** The lock can expire and change hands between the compare and the delete. It must be one atomic step.

**Q:** Lock service down: which should refuse, payment or rate limiter?
**A:** The payment refuses, since a duplicate costs money. The rate limiter lets requests through.
