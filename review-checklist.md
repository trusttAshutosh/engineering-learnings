# Review checklist

Ask these of any change, including code you did not type yourself. If you cannot answer one, that is what to study next.

**What if it happens twice, or at the same time?**
- [ ] Two identical requests in the same instant: who wins, and what stops the other? ([1](lessons/01-check-then-act.md))
- [ ] Can a repeat overwrite a success? ([4](lessons/04-idempotency.md))
- [ ] Can a finished record be reopened by accident? ([3](lessons/03-terminal-states.md))

**What if the other side is slow, down or strange?**
- [ ] Does every remote call have a time limit? Does the total fit the caller's limit? ([5](lessons/05-timeouts-retries-locks.md))
- [ ] Is a network call made inside a transaction? ([7](lessons/07-work-that-must-finish.md))
- [ ] If the process dies here, who finishes the work? ([7](lessons/07-work-that-must-finish.md))
- [ ] What happens with an unknown code or an empty reply? ([17](lessons/17-integrating-with-partners.md))

**What if the caller is hostile?**
- [ ] Can user B reach user A's object by changing an id, or by leaving out a filter? ([8](lessons/08-object-level-authorization.md))
- [ ] Is identity taken from the session and not from the request? ([8](lessons/08-object-level-authorization.md))
- [ ] Is any input joined into SQL, a path or a command? ([9](lessons/09-injection.md))
- [ ] Can the client choose something that skips a check? ([14](lessons/14-request-bodies.md))

**What about personal data?**
- [ ] What does this log, in every output format, also on errors?
- [ ] If encryption fails, is anything stored? ([10](lessons/10-encryption-and-tokens.md))

**What if there is much more data?**
- [ ] Is there a query or remote call inside a loop? ([13](lessons/13-n-plus-one.md))
- [ ] Is anything read fully into memory without a limit? ([15](lessons/15-untrusted-files.md))
- [ ] Who starves when a rate limit is reached? ([6](lessons/06-pace-dont-reject.md))

**Can it be released and undone?**
- [ ] Do old and new code both work during the deploy? ([16](lessons/16-schema-migrations.md))
- [ ] Is there a switch, and is its default the old behaviour? ([18](lessons/18-merges-and-releases.md))
- [ ] Do cached or queued items from the old version still load? ([19](lessons/19-cache-and-context.md))
- [ ] Did the merge drop anything? ([18](lessons/18-merges-and-releases.md))

## Design

- For every arrow: what if it fails, happens twice, or takes 30 seconds? ([D11](design/d11-decisions.md))
- Is a remote call made while a transaction or row lock is open? ([D1](design/d01-request-pipelines.md), [D4](design/d04-ledgers.md))
- Is "no duplicates" enforced by a unique constraint, or only by a search? ([D4](design/d04-ledgers.md))
- Can every open state be left without a human? ([D3](design/d03-state-machines.md))
- Does a re-run skip failed work as if it were done? ([D2](design/d02-stored-workflows.md))
- What happens when the tenant is missing? ([D6](design/d06-multi-tenancy.md))
- Who reads the dead letters? ([D7](design/d07-message-consumers.md))

**More questions that catch real bugs**
- [ ] After a read timeout, does the code say "failed" or send again? ([21](lessons/21-unknown-outcome.md))
- [ ] Can an old owner release or finish what now belongs to someone else? ([22](lessons/22-releasing-locks.md))
- [ ] Does a singleton hold anything that belongs to one request? ([23](lessons/23-hidden-shared-state.md))
- [ ] Is a decision made from a cache, or a cache written before the commit? ([24](lessons/24-cache-is-not-truth.md))
- [ ] Does a job page with OFFSET over rows that it changes? ([25](lessons/25-reading-many-rows.md))
- [ ] Could this fail, or be skipped, without anyone knowing? ([27](lessons/27-silent-failures.md))
- [ ] Is anything deleted before its replacement has been read and checked? What does an empty file do? ([30](lessons/30-replacing-data.md))
- [ ] Does a slow request save a whole object it loaded at the start? ([31](lessons/31-old-copies.md))
- [ ] Bulk work: does the answer name every item that failed? Do the counts add up? ([32](lessons/32-bulk-work.md))
- [ ] Is anything sent to others before the commit? ([33](lessons/33-after-commit.md))
- [ ] Is the header row of an uploaded file checked before the data? ([34](lessons/34-files-made-by-people.md))
- [ ] Do the scripts run from zero on an empty database? ([36](lessons/36-scripts-on-a-clean-database.md))
- [ ] When outside records are matched to ours, is each one claimed once, and freed if we fail? ([38](lessons/38-matching-payments.md))
