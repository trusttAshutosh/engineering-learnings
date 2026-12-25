# E. Spring: what "after commit" really means, and a full outbox

**Main authors:** [Juergen Hoeller](https://github.com/jhoeller) (Spring transactions), [Oliver Drotbohm](https://github.com/odrotbohm) (Spring Modulith) · **Builds on:** [lesson 7](../lessons/07-work-that-must-finish.md)
**Read:** the comment on `afterCommit` in [TransactionSynchronization](https://github.com/spring-projects/spring-framework/blob/e10abffd4398bfd17280ced2a992d348c8f0de8a/spring-tx/src/main/java/org/springframework/transaction/support/TransactionSynchronization.java), then [DefaultEventPublicationRegistry](https://github.com/spring-projects/spring-modulith/blob/9115f1d89ff292f97c2d5db7f771d3611af9834b/spring-modulith-events/spring-modulith-events-core/src/main/java/org/springframework/modulith/events/core/DefaultEventPublicationRegistry.java)

## Part 1: the warning in the documentation

The subtle bug in lesson 7 is described in Spring's own comment on `afterCommit()`. The transaction is committed, but its resources may still be active. Data access there still takes part in the old transaction, "with no commit following anymore!". Its advice is to use `PROPAGATION_REQUIRES_NEW` for any transactional work called from that point.

**Skill:** when you use a hook, a lock or a transaction feature, read the comment on the method itself. The traps are often written there.

## Part 2: lesson 7 as a library

Spring Modulith stores a row for each event and listener in the business transaction, then marks it as processing, completed or failed.

- **Marking a failure uses a new transaction**, because the listener's own transaction is being rolled back. Written there, the failure note would vanish with it.
- **Marking completion joins the current transaction**, so the listener's work and its "done" mark succeed or fail together. Consider this difference before copying `REQUIRES_NEW` everywhere.
- **Stale work is marked failed**, also when it is stuck in "processing". That covers a server that died in the middle.
- **Retries have a limit on work in flight**, a batch size and a minimum age.
- **Giving up is a policy**, not an accident: failed work can be marked as abandoned.
- The `Clock` is passed in, so tests control time.

## Try it

Draw the states of one background task in your system. For each state ask: if the server dies here, who picks it up?

## Recall

**Q:** Why does a normal save inside afterCommit sometimes disappear?
**A:** It joins a transaction that has already committed, and no further commit follows. It needs its own new transaction.

**Q:** Why record a failure in a new transaction but a completion in the current one?
**A:** The failing transaction rolls back and would take the note with it. Completion should stand or fall together with the work.
