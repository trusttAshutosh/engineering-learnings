# 33. Tell others after you save

**Problem.** You send "order approved" and then the save fails. Others now believe something that never happened.

**Fix.** Send the message only after the save is final.

> **Remember:** Save first. Tell others second.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>Wait only for what the screen needs</summary>

A screen shows a customer's income. The API behind it also loads tax, bank and credit details, one after another, since "we need them later". The user waits for four services to see one number.

Ask for each call: **does this answer need it?** If not, start it in the background and answer.

To do that safely:

- Save what the user sees **before** the background task starts. Give the task its own copy, so that it cannot overwrite the newer data.
- Decide what happens if it fails. Good: the next request notices the gap and tries again.
- The step that really needs the data must check that it is there. The background task is an early start, not a promise.
- Use your own thread pool with a limit, and pass on what the thread needs, such as the tenant.

Two calls that are both needed and do not depend on each other can run at the same time. The wait is then the slower one, not the sum.

</details>

<details><summary>Tell others only after the commit</summary>

```java
save(order);
events.send(new OrderApproved(order.id()));   // still inside the transaction
```

If the transaction rolls back, others already believe in an approval that does not exist. Even when all goes well, a fast consumer may look for the order **before** the commit and find nothing.

Send it after the commit. In Spring:

```java
if (!TransactionSynchronizationManager.isSynchronizationActive()) { events.send(event); return; }
TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
    @Override public void afterCommit() { events.send(event); }
});
```

The first line matters: without a transaction there is no commit to wait for. `@TransactionalEventListener` needs less code, but without a transaction it does **nothing** unless you set `fallbackExecution = true`.

**Limit:** if the server stops between commit and send, the event is lost. That is acceptable for a history entry. For money, write the event into a table in the same transaction (an *outbox*) and let a job send it ([lesson 7](07-work-that-must-finish.md)).

</details>

<details><summary>How to spot it in a code review</summary>

- `join()` on several calls when the response uses only one of them.
- Mail, SMS, a message or a cache change inside `@Transactional`.
- A background task whose failure nobody would notice.

</details>

<details><summary>Test yourself</summary>

**Q:** What two things go wrong when an event is sent inside the transaction?
**A:** It may describe something that is rolled back, and a consumer may look before the commit and find nothing.

**Q:** When is "after commit" not enough?
**A:** When the event must never be lost. The server can stop between commit and send, so use an outbox table.

**Q:** You move a slow call to the background. What must the later step do that needs its result?
**A:** Check that the result is there, and fetch it or stop if it is not.

</details>

**Learned from:** Harini P (letting a screen wait only for what it shows); Ritika Bhadani (sending events only after the commit).
