# B. HikariCP: why a small pool is faster

**Main author:** [Brett Wooldridge](https://github.com/brettwooldridge) · **Builds on:** [lesson 2](../lessons/02-self-inflicted-lock-wait.md), [lesson 5](../lessons/05-timeouts-retries-locks.md)
**Read:** [About Pool Sizing](https://github.com/brettwooldridge/HikariCP/wiki/About-Pool-Sizing) first, then `getConnection` in [HikariPool](https://github.com/brettwooldridge/HikariCP/blob/a4d93f4f85517f90e632b795486d7102e933d7ff/src/main/java/com/zaxxer/hikari/pool/HikariPool.java) and `borrow` in [ConcurrentBag](https://github.com/brettwooldridge/HikariCP/blob/a4d93f4f85517f90e632b795486d7102e933d7ff/src/main/java/com/zaxxer/hikari/util/ConcurrentBag.java)
**Lab:** `java labs/PoolDeadlock.java`

## The idea

A database with 8 cores does not work faster with 200 active queries; it spends its time switching between them. The article's starting point is `(cores x 2) + disks`, then measure. Let requests wait briefly in the pool rather than all at once in the database.

## The formula worth remembering

If one thread needs several connections **at the same time**, for example because of `REQUIRES_NEW`, the pool can lock up: every thread holds one and waits for another.

```text
minimum pool size = threads x (connections per thread - 1) + 1
8 threads, 2 connections each  ->  9
```

This is the minimum that avoids deadlock, not the best size. Spring users have [reported exactly this](https://github.com/spring-projects/spring-framework/issues/26250).

## What to notice in the code

- **One time budget.** `getConnection` starts with a total timeout and subtracts the time already used on each loop. It does not restart the clock after a dead connection.
- **Check only when it pays.** A connection used in the last 500 ms is trusted; an older one is tested first.
- **Random variation in lifetimes.** Each connection's maximum age is shortened by a random amount, so that they do not all expire and reconnect together. The same trick suits cache expiry.
- **Compare-and-set for ownership.** A connection moves from `NOT_IN_USE` to `IN_USE` atomically. It is the conditional `UPDATE` again, in memory.
- **Fast path first.** A thread tries the connections it used last, then the shared list, then waits for a hand-over.

## A good argument to read

[Issue 2398](https://github.com/brettwooldridge/HikariCP/issues/2398): the pool wasted CPU with virtual threads. A user reported it with versions, thread dumps and the exact line. A second person reproduced it and showed that the first proposed fix **slowed the normal case to about a third**, then wrote a narrower one. Measure what your fix does to everyone else.

## Recall

**Q:** 10 threads each need 2 connections at once. What is the smallest pool that cannot deadlock?
**A:** 10 x (2 - 1) + 1 = 11. At least one thread can always get its second connection and finish.

**Q:** Why give each connection a slightly different maximum age?
**A:** Otherwise all of them, created together at startup, expire together and cause a burst of reconnects.
