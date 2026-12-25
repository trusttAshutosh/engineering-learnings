# Glossary

Short meanings of words used in the lessons. The number is the lesson that explains more.

| Word | Meaning |
|---|---|
| Atomic | Happens completely or not at all, and nobody can get in between. ([1](lessons/01-check-then-act.md)) |
| Backoff, jitter | Waiting longer after each failed try, plus a random part, so that clients do not all return at once. ([5](lessons/05-timeouts-retries-locks.md)) |
| Claim | Marking work as "mine" so that no other server starts it. ([1](lessons/01-check-then-act.md)) |
| Commit, rollback | Making a transaction's changes permanent, or undoing them all. ([28](lessons/28-short-transactions.md)) |
| Compare-and-delete | Removing a lock only if it still holds your token, in one step. ([22](lessons/22-releasing-locks.md)) |
| Dead-letter topic | Where messages go that failed too many times. ([D7](design/d07-message-consumers.md)) |
| Deadlock | Two parties, each waiting for what the other holds. ([2](lessons/02-self-inflicted-lock-wait.md)) |
| Fail open, fail closed | When a check cannot run: let it pass, or refuse. ([22](lessons/22-releasing-locks.md)) |
| Idempotent | Doing it twice has the same effect as doing it once. ([4](lessons/04-idempotency.md)) |
| Idempotency key | A value that lets the receiver recognise a repeat. ([4](lessons/04-idempotency.md)) |
| Isolation level | How much a transaction sees of the changes others make. ([31](lessons/31-old-copies.md)) |
| Keyset paging | Reading the next page with "id greater than the last one". ([25](lessons/25-reading-many-rows.md)) |
| Lost update | One save silently overwriting another. ([31](lessons/31-old-copies.md)) |
| Maker-checker | One person enters, a second one approves. ([D5](design/d05-maker-checker.md)) |
| Migration | A numbered script that changes the database structure. ([16](lessons/16-schema-migrations.md)) |
| N+1 | One query for a list, then one more for each row. ([13](lessons/13-n-plus-one.md)) |
| Outbox | A table for messages to send, written in the same transaction as the data. ([7](lessons/07-work-that-must-finish.md)) |
| Race condition | The result depends on who happens to be faster. ([1](lessons/01-check-then-act.md)) |
| Singleton | An object that exists once and is used by every request. ([23](lessons/23-hidden-shared-state.md)) |
| Sweeper | A job that looks for unfinished work and completes it. ([7](lessons/07-work-that-must-finish.md)) |
| Tenant | One of several customers who share a system. ([D6](design/d06-multi-tenancy.md)) |
| Terminal state | A state that nothing may leave, such as "paid". ([3](lessons/03-terminal-states.md)) |
| TTL | Time to live: when an entry disappears by itself. ([24](lessons/24-cache-is-not-truth.md)) |
| Unknown outcome | You asked, and no answer came: it may have happened. ([21](lessons/21-unknown-outcome.md)) |
