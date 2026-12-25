# 28. Do not hold a lock while you wait

**Problem.** You lock an order, then call a partner that takes 60 seconds. Everyone who needs that order waits too.

**Fix.** Save "about to call" and finish the transaction. Call. Then save the result in a new one.

> **Remember:** Never call another system while a transaction is open.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem in detail</summary>

One transaction covers the whole request: write a log row, call the partner (up to 60 seconds), save the result. The row stays locked during the call. A second request for the same order waits 50 seconds and fails with a lock timeout, and the user sees "unexpected error".

</details>

<details><summary>What works: three phases</summary>

```text
transaction 1   save "about to call", with your reference     commit
no transaction  call the partner
transaction 2   save the outcome                              commit
```

No lock is held while waiting. If the server dies during the call, transaction 1 has left proof that a call was under way, so a job can find it and ask for the status ([lesson 21](21-unknown-outcome.md)).

**Save the reference before you send it.** If the reference is created while the request is being built and is stored only with the answer, a timeout leaves you with nothing to ask about. Create it, commit it, then send it.

In Spring: `REQUIRES_NEW` for the short parts and `NOT_SUPPORTED` around the call. Remember that a method called inside the same class does not pass through the proxy, so its annotation is ignored.

</details>

<details><summary>The bookkeeping must not change the truth</summary>

The partner **accepts** the order. Then your own status update fails, because of a deadlock or a full pool. If that exception escapes, the customer reads "failed" for an order that exists.

After the partner has answered, **their answer stands**:

- Catch errors of your own bookkeeping, log them as an error with ids, and count them.
- Give the customer the partner's outcome.
- Leave the row as "in progress", so that a clean-up job finds and repairs it.

This is the opposite of "never swallow an exception", and the difference matters: the main work is finished, the error is **reported**, and something will **repair** it. Without all three, do not do it.

</details>

<details><summary>When this is not enough</summary>

- You give up "all or nothing". Every state between the phases needs a name and someone who cleans it up.
- `REQUIRES_NEW` needs a second connection while the first is held ([PoolDeadlock](../labs/PoolDeadlock.java)). Best is not to have an outer transaction at all.
- An inner transaction that touches a row the outer one has changed waits for itself.

</details>

<details><summary>Finding the blocker</summary>

When a lock wait times out, the log shows the **victim**. At that moment, query the database for its current lock waits and log who is blocking. It turns days of guessing into one line.

</details>

<details><summary>Test yourself</summary>

**Q:** When must your own reference for a partner call be stored?
**A:** Before the call, and committed. After a timeout it is the only way to ask what happened.

**Q:** What are the three phases around a slow external call?
**A:** Save the intention and commit, call without a transaction, save the outcome in a new transaction.

**Q:** The partner accepted, but your status update fails. What does the customer see?
**A:** The partner's outcome: accepted. Your failed write is logged, counted and repaired later.

**Q:** When is it right to catch an error and go on?
**A:** When the main work is done, the error is reported, and something will repair the leftover.

</details>

**Related:** [lesson 2](02-self-inflicted-lock-wait.md), [D1](../design/d01-request-pipelines.md)

**Learned from:** Deepankar Sarkar (the three phases, and bookkeeping that cannot change the outcome); Rohit Devi (saving the reference before it is sent).
