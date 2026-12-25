# 31. Do not save an old copy

**Problem.** You load an order and wait 40 seconds. Meanwhile a colleague changes it. You save your copy, and the change is gone.

**Fix.** Update only the field you mean to change.

> **Remember:** Saving the whole object also saves its old values.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem in detail</summary>

Request A loads an order and calls a slow partner. Meanwhile request B adds the customer type and commits. A fails after 40 seconds, sets `status = FAILED` on **its copy** and saves. The save writes every column, so the customer type is empty again. There is no error, and B was told "saved".

This is a **lost update**. The long wait makes it likely, and failure paths are where it hides, because few people test them.

</details>

<details><summary>The fix in detail</summary>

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

</details>

<details><summary>When this is not enough</summary>

Loading again makes the gap small but does not close it. Only 1, 2 and 4 are safe when two writers arrive together.

</details>

<details><summary>How to spot it in a code review</summary>

- `load`, then a remote call, then `save(entity)`.
- `catch` blocks that save an object loaded at the start.
- `saveAll(list)` after parallel work without a check for failures.

</details>

<details><summary>Test yourself</summary>

**Q:** How can a failing request delete data that another request saved?
**A:** It saves its whole old copy, and every column goes back to the value it had when the copy was loaded.

**Q:** Name three safe ways to avoid a lost update.
**A:** Update only the changed columns, add the expected old state to the WHERE, or use a version column.

**Q:** Why should a job not save rows that did not change?
**A:** The "last updated" date would no longer tell you when the data changed.

</details>

**Run it:** `java labs/StaleSave.java` · **Related:** [lesson 3](03-terminal-states.md)

**Learned from:** Harini P (reloading the row before saving a failure); Anuradha Dhanakodi (changing a status only from an allowed one, and not saving what a failed worker returns); Sristi G C (saving only when something changed).
