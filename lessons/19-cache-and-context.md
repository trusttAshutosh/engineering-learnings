# 19. A new thread forgets the user

**Problem.** You start work on another thread. The log lines lose the user's id, or show the previous user's.

**Fix.** Copy the id to the new thread, and remove it when the work ends.

> **Remember:** Give the user's id to every new thread yourself.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>Part A: objects in a cache</summary>

An entity is stored in Redis as JSON. Someone adds a convenience getter:

```java
public TimeUnit getValidityAsJavaUnit() { ... }   // computed, no field, no setter
```

The serialiser writes it as a property. Reading fails with "unrecognised field". The first request works because it comes from the database; **every later one fails**, until the entry expires.

What works:

- Cache a small dedicated type rather than the entity. At the least, mark computed getters as ignored.
- Test the round trip: write, read, compare.
- **Old entries outlive the deploy.** Change the key version (`template:v2:...`) or clear them when the shape changes.
- Put the tenant in the key. A key without it shows one customer's data to another.
- Do not cache failures or half-finished states by accident.

</details>

<details><summary>Part B: context tied to a thread</summary>

Logging context (request id, tenant, user) usually lives in a `ThreadLocal`. It disappears when:

- work moves to another thread (`@Async`, pools, `CompletableFuture`);
- the context is cleared before the last log line, for example by an interceptor that finishes before an outer filter logs;
- a message is consumed in another process.

And it can **leak**: a pool thread keeps the last user's context and the next task logs, or acts, as that user.

What works:

- Wrap tasks: copy the context at submit, set it at start, undo it in `finally`. Clear it on a fresh pool thread, but restore the old value if the thread may already have had one ([study H](../open-source/h-context-propagation.md)). Spring offers a `TaskDecorator` for this.
- Read request-bound values first, then pass them as parameters to background work.
- Put the request id into outgoing headers and messages, so one search shows the whole journey.
- Failures in logging must not affect the response.

</details>

<details><summary>Test yourself</summary>

**Q:** Why did the first request succeed and the following ones fail?
**A:** The first read the database and only wrote the cache. The rest read the cache, where deserialising failed.

**Q:** Why clear a ThreadLocal in finally?
**A:** Pool threads are reused. Without clearing, the next task inherits the previous user's context.

</details>

**Learned from:** Ashutosh Kumar.
