# 31. Do not write back an old copy

**Learned from:** Harini P (reloading the row before saving a failure); Anuradha Dhanakodi (changing a status only from an allowed one, and not saving what a failed worker returns); Sristi G C (saving only when something changed).

**Lab:** `java labs/StaleSave.java` · **Builds on:** [lesson 3](03-terminal-states.md)

## What goes wrong

Request A loads an order and calls a slow partner. Meanwhile request B adds the customer type and commits. A fails after 40 seconds, sets `status = FAILED` on **its copy** and saves. The save writes every column, so the customer type is empty again. There is no error, and B was told "saved".

This is a **lost update**. The long wait makes it likely, and failure paths are where it hides, because few people test them.

## What works

**1. Update only what you mean to change.**

```sql
UPDATE orders SET status = 'FAILED', reason = ? WHERE id = ?
```

**2. If the old state matters, say so,** and look at the number of rows changed:

```sql
UPDATE orders SET status = 'LINK_SENT' WHERE id = ? AND status IN ('PENDING','LINK_SENT')
```

Zero rows means someone else moved it on. Skip it and log that.

**3. If you must save a whole object, load it again first,** in a new short transaction. Inside the old one, MySQL's default isolation shows you the row as it was at your first read.

**4. Or add a version column** (`@Version` in JPA). The second writer then gets an error rather than silently winning.

**5. Save only if something is different.** Otherwise "last updated" says when a job looked at the row, not when the row changed, and that date becomes useless.

**In parallel jobs,** a worker that failed must not hand back its half-changed object for the final `saveAll`. Return "nothing", and count it.

## Limits

Loading again makes the gap small but does not close it. Only 1, 2 and 4 are safe when two writers arrive together.

## Spot it in review

- `load`, then a remote call, then `save(entity)`.
- `catch` blocks that save an object loaded at the start.
- `saveAll(list)` after parallel work without a check for failures.

## Recall

**Q:** How can a failing request delete data that another request saved?
**A:** It saves its whole old copy, and every column goes back to the value it had when the copy was loaded.

**Q:** Name three safe ways to avoid a lost update.
**A:** Update only the changed columns, add the expected old state to the WHERE, or use a version column.

**Q:** Why should a job not save rows that did not change?
**A:** The "last updated" date would no longer tell you when the data changed.
