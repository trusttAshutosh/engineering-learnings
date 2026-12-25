# Learning from strong open-source projects

Each study takes a problem from the [lessons](../README.md) and shows how a well-known project solves it. Links point to the exact version that was read, so line references stay valid. The code belongs to its authors; these are notes about it.

**How to use one:** redo the related lesson, read the study, then open the linked file and find each point yourself. One a week is plenty.

| | Study | People to follow | After lesson |
|---|---|---|---|
| A | [ShedLock: a lock in two SQL statements](a-shedlock.md) | Lukas Krecan | 1, 5 |
| B | [HikariCP: why a small pool is faster](b-hikaricp.md) | Brett Wooldridge | 2, 5 |
| C | [Resilience4j: a limiter without locks](c-resilience4j.md) | Bohdan Storozhuk, Robert Winkler | 6 |
| D | [AWS SDK: retries that do not make it worse](d-aws-sdk-retries.md) | Manuel Sugawara | 5 |
| E | [Spring: after commit, and a full outbox](e-spring-transactions.md) | Juergen Hoeller, Oliver Drotbohm | 7 |
| F | [Spring: caching a request body](f-spring-body-caching.md) | Juergen Hoeller, Brian Clozel | 14 |
| G | [Tink: an API that is hard to misuse](g-tink.md) | Jürg Wullschleger, tholenst | 10 |
| H | [Micrometer: context between threads](h-context-propagation.md) | Rossen Stoyanchev | 19 |
| J | [Kafka: recognising a repeat](j-kafka.md) | Jason Gustafson | 4, D7 |
| K | [Temporal: architecture of a workflow engine](k-temporal.md) | stephanos, alexshtin, bergundy | 7, D2 |
| I | [How strong contributors work](i-how-they-work.md) | Norman Maurer, Ben Manes and others | any |

Start with **A**, **D** and **I**: they are short and useful at once.

## Ideas for later

- Caffeine: how a cache decides what to keep
- Netty: timers for very many timeouts
