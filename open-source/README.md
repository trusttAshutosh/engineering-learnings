# Learning from strong open-source projects

Each study takes a problem from the [lessons](../README.md) and shows how a well-known project solves it. Links point to the exact version that was read, so line references stay valid. The code belongs to its authors; these are notes about it.

**How to use one:** redo the related lesson, read the study, then open the linked file and find each point yourself. One a week is plenty.

| | Study | People to follow | After lesson |
|---|---|---|---|
| A | [ShedLock: a lock in one table row](a-shedlock.md) | Lukas Krecan | 1, 5 |
| B | [HikariCP: small pools are faster](b-hikaricp.md) | Brett Wooldridge | 2, 5 |
| C | [Resilience4j: counting without locks](c-resilience4j.md) | Bohdan Storozhuk, Robert Winkler | 6 |
| D | [AWS SDK: retries with a limit](d-aws-sdk-retries.md) | Manuel Sugawara | 5 |
| E | [Spring: after the commit](e-spring-transactions.md) | Juergen Hoeller, Oliver Drotbohm | 7 |
| F | [Spring: copying a request body](f-spring-body-caching.md) | Juergen Hoeller, Brian Clozel | 14 |
| G | [Tink: hard to use wrongly](g-tink.md) | Jürg Wullschleger, tholenst | 10 |
| H | [Micrometer: put the old value back](h-context-propagation.md) | Rossen Stoyanchev | 19 |
| J | [Kafka: spotting a repeat](j-kafka.md) | Jason Gustafson | 4, D7 |
| K | [Temporal: code that survives a crash](k-temporal.md) | stephanos, alexshtin, bergundy | 7, D2 |
| I | [Explain your change](i-how-they-work.md) | Norman Maurer, Ben Manes and others | any |

Start with **A**, **D** and **I**: they are short and useful at once.

## Ideas for later

- Caffeine: how a cache decides what to keep
- Netty: timers for very many timeouts
