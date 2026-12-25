# 4. The second call must do no harm

**Problem.** The same order is sent twice. The first is booked. The second fails, and "failed" overwrites the success.

**Fix.** Give each order an id and store it with a UNIQUE constraint. If it is already there, return the first answer.

> **Remember:** People and programs repeat requests. The second one must change nothing.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem in detail</summary>

A submit is sent twice for one order. The first call books it. The second reaches the partner again, fails there ("already exists"), and that failure overwrites the success. The customer has the product and the system says `FAILED`.

Repeats are normal: double clicks, client retries, gateway retries, redelivered messages, a callback arriving while a poll is running.

</details>

<details><summary>The fix in detail</summary>

1. **Look for proof that it already happened** before doing anything. The best proof is the result itself, such as the booking number, not a status field that other code can change.
2. Return the **same success response** as the first time. Write nothing and send no second message.
3. For repeats arriving at the same instant, add a claim ([lesson 1](01-check-then-act.md)). A lookup alone does not stop them.
4. If the partner supports an idempotency key, send one that is stable per operation, not per attempt.
5. If a callback and a user request can both apply a result, send both through one function, so there is one place that says "already applied".

</details>

<details><summary>Which retries are safe?</summary>

| Operation | Repeat it? |
|---|---|
| Read | Yes |
| Set a document with a fixed id to a fixed value | Yes |
| Create with a server-generated id | No, unless there is an idempotency key |
| "Add 10" | No |

A **timeout does not mean failure**. It means unknown. For unsafe operations, ask the partner for the status first.

</details>

<details><summary>How to spot it in a code review</summary>

- A retry wrapped around a create or a payment.
- A failure branch that writes a status without checking for an earlier success.
- A message consumer that assumes each message arrives once.

</details>

<details><summary>Test yourself</summary>

**Q:** Why check for a booking number rather than status = SUCCESS?
**A:** The number exists only if the booking happened. A status can be overwritten or never written, which is exactly the case you need to catch.

**Q:** A create call timed out. What do you know?
**A:** Nothing about the result. It may have succeeded. Query the status, or retry with the same idempotency key.

</details>

**Learned from:** Ashutosh Kumar.
