# 2. Waiting for yourself

**Problem.** A request hangs for exactly 50 seconds, then fails. It opened a second transaction, and that one waits for the first. The first waits for the second.

**Fix.** Do both changes in one transaction.

> **Remember:** MySQL gave up after 50 seconds? Look for a lock.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem in detail</summary>

A call hangs for exactly 50 seconds and then fails with "lock wait timeout exceeded". No other user is active.

```text
Transaction A:  UPDATE log SET status='PENDING' WHERE order_id=7   -- matches 0 rows
Transaction B:  INSERT INTO log (order_id, ...) VALUES (7, ...)    -- waits for A
```

Both transactions belong to the **same request**. The insert helper was marked `REQUIRES_NEW`, so it opened a second connection. A cannot finish until B returns, and B cannot run until A finishes. The database sees one waiting transaction, not a cycle, so its deadlock detector does not help. Only the timeout ends it.

The surprise is that an `UPDATE` matching **no rows** still locks something. In MySQL InnoDB at `REPEATABLE READ`, it locks the gap where the row would be, so that no other transaction can insert there.

</details>

<details><summary>The fix in detail</summary>

Do the update and the insert in the same transaction. Use `REQUIRES_NEW` only for data the outer transaction has not touched.

</details>

<details><summary>How to diagnose it</summary>

- Failure after a suspiciously round time (50 s is the InnoDB default) means a lock wait, not slow work.
- While it hangs, run `SHOW ENGINE INNODB STATUS` or query `performance_schema.data_lock_waits` to see who blocks whom.
- If blocker and waiter come from the same application thread, look for a nested new transaction.

</details>

<details><summary>Limits and neighbours</summary>

- The caller may time out first (say 30 s) and report a network error, which hides the real cause. Compare timeouts along the whole chain.
- `REQUIRES_NEW` also holds two connections per request. Under load, a pool can be used up by outer transactions all waiting for an inner connection.
- Two transactions can both hold the same gap lock. If both then insert, that is a real deadlock and one is rolled back.

</details>

<details><summary>How to spot it in a code review</summary>

- `REQUIRES_NEW` called from inside a transaction that already wrote to the same table.
- "Update, and if nothing changed, insert" split over two transactions.

</details>

<details><summary>Test yourself</summary>

**Q:** Why did the database not detect a deadlock?
**A:** Transaction A was waiting in application code, not on a database lock. The database saw only B waiting for A, which is not a cycle.

**Q:** What can an UPDATE that matches no rows lock?
**A:** In InnoDB at REPEATABLE READ, the index gap where the row would be, which blocks inserts into that gap.

**Q:** Name two costs of REQUIRES_NEW.
**A:** It uses a second connection while the first is held, and it can block on locks held by its own caller.

</details>

**Learned from:** Ashutosh Kumar.
