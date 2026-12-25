# D10. Replacing a framework gradually

**Learned from:** Deepankar Sarkar.

## The problem

Imagine an in-house framework that has served a company well for years. Now it slows people down: new colleagues must learn it, tools do not understand it, upgrades are hard. Hundreds of APIs use it.

A complete rewrite would stop new features for a year and lose rules that nobody wrote down.

## The design: old and new side by side

Known as the *strangler fig*:

1. The **gateway** routes by version. `/v1/...` goes to the old engine, `/v2/...` to ordinary controllers with typed requests.
2. **New services use only the new style.** Old APIs stay until there is a reason to touch them.
3. **Both share the important parts**: tenant, user, trace id, error format. A request may cross both worlds, and logs must still join up.
4. **Write one page on how to do it now**, with an example to copy, and a list of what *not* to bring along.

## Respect the old design

Before you criticise a structure, find out what it solved. An engine that looks odd today gave every API audit, one error format and one transaction rule, at a time when frameworks did not. List those benefits first: **the new way must provide them too**, or teams will quietly lose them.

## Large upgrades

A new language or framework version across many services goes best in this order: shared libraries, one small service, then the rest in groups. Keep a list of traps as you meet them. "This registration file moved; the old one is ignored **without an error**" saves the next team a day.

## What to watch for

- **Two ways for years.** Every shared change must be made twice. Agree on what triggers a migration.
- **A new style that imports the old engine** has the cost of both.
- **Shared libraries tie releases together.** One change can touch every service. Keep them small and compatible.
- **New speed shows old bugs.** Virtual threads, for example, bring far more parallel work, and shared mutable fields that were harmless begin to leak between users.

## Recall

**Q:** What must you list before replacing an old framework?
**A:** What it provides for free, such as audit, error format, tracing and transactions, so that the new way keeps it.

**Q:** What must the old and the new style share while both exist?
**A:** The request context: tenant, user, trace id and error format.
