# D6. Many customers, one system

**Problem.** Several companies use one system. Each must see only its own data.

**Fix.** Know the company on every request. If it is missing, stop with an error.

> **Remember:** Never guess which customer it is.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The choice</summary>

| Model | Isolation | Cost and effort |
|---|---|---|
| Shared tables with a `tenant_id` | Weakest: one missing `WHERE` leaks data | Lowest |
| A schema or database per tenant | Strong, and separate backups | Migrations and pools multiply |
| A deployment per tenant | Strongest | Highest |

Regulated customers often require the second or third.

</details>

<details><summary>How a database per tenant works</summary>

1. The entry point reads the tenant from the **authenticated** request.
2. It is kept in the thread's context.
3. A routing data source returns that tenant's connection pool, created on first use.
4. The context is cleared at the end.

Business code never mentions tenants.

The tenant must also be part of **everything else that is shared**: cache keys, message topics, file paths, log lines, metrics, locks. The simplest protection is an API that demands it: `cache.get(tenant, key)`.

</details>

<details><summary>Tenant differences</summary>

Use this order: settings, then a rule or template that overrides the default, then a plugin ([D9](d09-ports-and-plugins.md)). `if (tenant == "X")` in business code is the start of a fork.

</details>

<details><summary>What to watch for</summary>

- **What happens with no tenant?** Falling back to a default database seems friendly. It means that a lost context or a failed pool reads and writes **the wrong place, quietly**. Throw an error. If start-up code really needs the common database, let it ask for that by name.
- **New threads lose the context.** Async work, schedulers and message consumers must set it.
- **Connections add up:** tenants x pool size x service instances. Fifty tenants with 20 connections on 4 servers is 4,000.
- **One noisy tenant** can use up shared threads. Set limits per tenant.
- **Migrations** run many times and can fail for one tenant only. Record the version for each.

</details>

<details><summary>Test yourself</summary>

**Q:** Why is a default database a dangerous fallback when the tenant is unknown?
**A:** The request does not fail; it silently reads or writes the wrong data. It should fail loudly.

**Q:** Besides the database, what must include the tenant?
**A:** Everything shared: cache keys, topics, file paths, locks, logs and metrics.

</details>

**Related:** [lesson 19](../lessons/19-cache-and-context.md)

**Learned from:** Prabhav Sachin Sunil (one data source per tenant); Deepankar Sarkar (tenant-aware shared components).
