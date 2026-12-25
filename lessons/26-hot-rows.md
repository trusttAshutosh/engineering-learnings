# 26. Everybody wants the same row

**Problem.** Every order needs the next number from one row. A hundred requests wait in line for it.

**Fix.** Take 500 numbers at once and hand them out from memory. A restart loses some, so gaps must be allowed.

> **Remember:** If many wait for one row, use it less often.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem in detail</summary>

Every order needs the next invoice number. It is one row: lock, add one, commit. With 100 threads, 99 are waiting. More servers do not help, since they queue for the same row.

</details>

<details><summary>Fix 1: take numbers in blocks</summary>

A server reserves 500 numbers in one short transaction and hands them out from memory. The row is locked once instead of 500 times.

The price is **gaps**: after a restart, the rest of the block is lost. Never duplicates, but gaps. So ask first: *must* there be no gaps? For internal ids it does not matter. For legal invoice numbers it might.

Details that a careful version handles:

- Take the block in its **own** transaction, committed before the numbers are used.
- Reset at midnight? Then the block must end at midnight **of the database clock**.
- Near the maximum? Warn early. A sequence that starts again from 1 creates duplicates.
- Release it **switched off**, and turn it on for one sequence at a time.

</details>

<details><summary>Fix 2: one atomic step instead of lock, read, write</summary>

A rate limiter that takes a lock, reads a counter, adds one and saves needs several network trips and a queue. Redis can do it in one:

```lua
local n = redis.call('INCR', KEYS[1])
if redis.call('PTTL', KEYS[1]) < 0 then redis.call('PEXPIRE', KEYS[1], ARGV[1]) end
return n
```

Checking the expiry **every time**, and not only for the first hit, repairs a key that somehow lost it. Otherwise that user would stay blocked for ever.

A fixed window allows up to double the limit around its border. That is fine against abuse, but not for a contract limit.

**Build keys so that users cannot shape them:** `limit:upload:<user>`, with the type first. If user input comes first, a clever name can hit another counter.

</details>

<details><summary>The general idea</summary>

When many need one thing: ask **less often** (blocks, batches), make the step **smaller** (atomic), or **split** it (several rows, added up when read).

</details>

<details><summary>Test yourself</summary>

**Q:** What do you gain and lose by reserving numbers in blocks?
**A:** Far fewer locks on the hot row, but gaps when a server restarts. There are no duplicates.

**Q:** Why check the expiry on every hit of a counter?
**A:** A key without an expiry never resets, and that user would be blocked for ever.

</details>

**Learned from:** Deepankar Sarkar (numbers in blocks and the atomic counter).
