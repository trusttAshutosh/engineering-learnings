# 5. Every wait needs a limit

**Problem.** One call to another system hangs. The lock around it expires. A second request starts the same work.

**Fix.** Give every call a time limit. Add up all tries: the total must be shorter than the lock.

> **Remember:** Limit each try, and the total time of all tries.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem in detail</summary>

A long-lived connection to a cloud database dies silently: a firewall drops it and neither side is told. The next call waits on `future.get()` with no limit. The gateway gives up at 60 s and returns 503, for minutes, until the client library notices.

A lock guarding that call expires after 10 s while the call is still hanging. A second request takes the lock and does the same work again.

</details>

<details><summary>The fix in detail</summary>

- **Keepalive** pings find dead connections even when idle.
- **A bound on every wait.** `future.get(15, SECONDS)`, never `future.get()`.
- **Few retries, only for retryable errors** (timeout, unavailable) and only for repeatable operations ([lesson 4](04-idempotency.md)).
- **Do the sum.** The total must fit inside the caller's timeout:

```text
worst case = attempts x wait + (attempts - 1) x delay
           = 2 x 15 s + 0.5 s = 30.5 s   < 60 s gateway limit
lock TTL   = worst case + margin         = 35.5 s
```

- Derive the lock time from the same settings in code, so that changing a timeout cannot silently break the lock.
- Keep a switch that restores the old behaviour. If the new settings are invalid, log an error and use the old client rather than failing to start.

</details>

<details><summary>When this is not enough</summary>

- Retries multiply through layers. Three layers with 3 attempts each make 27 calls. Retry in one layer.
- When many clients retry, add random jitter so they do not return together.
- A lock with an expiry is never a perfect guarantee, because a paused process can wake after it. Critical writes still need a check on the write itself.

</details>

<details><summary>How to spot it in a code review</summary>

- `.get()` or `.join()` without a timeout.
- An HTTP client with no explicit connect and read timeouts.
- A lock TTL written as a constant near a call with a configurable timeout.
- `catch (Exception e) { retry }`.

</details>

<details><summary>Test yourself</summary>

**Q:** Gateway limit 60 s, 3 attempts of 25 s each. What happens?
**A:** Up to 75 s of work. The caller has already received an error at 60 s while you are still retrying.

**Q:** Why must a lock outlive the worst case of the work it guards?
**A:** Otherwise it expires mid-work and a second worker starts the same job.

**Q:** Why does an idle connection need keepalive?
**A:** A dropped connection gives no signal. Without pings, the first real request discovers it by hanging.

</details>

**Run it:** `java labs/RetryBudget.java`

**Learned from:** Ashutosh Kumar.
