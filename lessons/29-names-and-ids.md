# 29. One id, one use

**Problem.** One id is used to find log lines and also to block repeats. A valid second step is blocked as a repeat.

**Fix.** Use two ids: one to find log lines, one to block repeats.

> **Remember:** An id with two uses will fail at one of them.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>JSON names are a contract</summary>

A class has `boolean isActive`. Which JSON name does it get: `isActive` or `active`? It depends on the library, its version, and whether it uses the field, the getter or the constructor. After an upgrade, one team's `{"active": true}` was no longer understood and the API answered 500.

- **Write the name down** when it matters: `@JsonProperty("active")`.
- Accept the old name as well for a while (`@JsonAlias`).
- Call the field `active`, without `is`.
- Use `Boolean` when "not sent" is different from "false".
- Keep one test with the **exact JSON a real client sends**. Tests that build Java objects never see this bug.

</details>

<details><summary>One id, one meaning</summary>

A system used one request id for two things: to **follow** a request through the logs and to **refuse duplicates**. An approval service passed the original id on when it called the next API. The gateway said "duplicate request" and stopped a perfectly good call.

| Id | Changes when | Used for |
|---|---|---|
| Trace id | Never, along the whole chain | Finding log lines |
| Request id | On every call | One hop |
| Idempotency key | Only for new **business** intent; the same on a retry | Refusing repeats |

If you must make a new id, log the old and the new one together, so that the chain can still be followed.

</details>

<details><summary>Compare as the database compares</summary>

Your code says `"José"` and `"jose"` are different. The database's collation may say they are the same. A lock key built in Java then differs, while the rows collide. Normalise in one place, the way the column does: case, accents, trailing spaces.

</details>

<details><summary>Before a large upgrade</summary>

1. Collect real request and response samples.
2. Turn them into tests that pass **before** the upgrade.
3. Upgrade, and look at each difference.

</details>

<details><summary>Test yourself</summary>

**Q:** Which kind of test catches a changed JSON name?
**A:** One that parses the exact JSON a real client sends. Tests that create Java objects skip that step.

**Q:** Why should a trace id not be used to detect duplicates?
**A:** It stays the same along the whole chain, so valid follow-up calls look like repeats.

**Q:** When should an idempotency key change?
**A:** Only for a new business intent. A retry of the same intent must send the same key.

</details>

**Learned from:** Abhishek Puranik (fixed JSON names, and a fresh id for each call); Deepankar Sarkar (comparing keys the way the database does).
