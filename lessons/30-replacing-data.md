# 30. Read first, delete later

**Problem.** A tool deletes the old prices, then opens the new file. The file is empty. Now there are no prices.

**Fix.** Read and check the whole file first. Then delete and insert in one short step.

> **Remember:** Never destroy the old before you hold the new.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem in detail</summary>

A tool loads a price list: remove the old rows, read the file, insert the new ones. It works for a year. Then:

- The sheet has been renamed. The reader finds no rows, and the table was **already emptied**.
- The file covers five shops. Shops 1 and 2 have had their old rows deleted when shop 3 fails on a bad code. The inserts were planned for the end, so shops 1 and 2 now have nothing.
- The error is caught and logged, and the tool ends normally.

The cause is the order: it destroys first and finds out later whether it has a replacement.

</details>

<details><summary>What works: read, plan, write</summary>

```java
List<Price> wanted = readAndValidate(file);           // 1. no database change yet
if (wanted.isEmpty()) throw new IllegalStateException("no rows in " + file);

List<Long> toDelete = new ArrayList<>();              // 2. plan, reads only
List<Price> toInsert = new ArrayList<>();
for (Shop shop : shops) plan(shop, wanted, toDelete, toInsert);

store.replace(toDelete, toInsert);                    // 3. one short transaction
```

- Everything likely to fail (file, sheet name, number formats, unknown codes) fails in steps 1 and 2, **when nothing has changed**.
- **An empty input is an error, not an instruction to delete everything.** If "remove all" is a real wish, give it its own explicit option.
- Compare in memory with a set of keys. That avoids one query per row, and `if (seen.add(key))` also drops a row listed twice in the file.
- Write only the difference. Unchanged rows keep their ids and their history.
- The plan can be printed. "Would delete 4,812, insert 3" is a free dry run, and a good place for a limit: stop if more than, say, 20% would disappear.

</details>

<details><summary>Why not just put a transaction around it all?</summary>

That does undo the deletes, and it is the natural first idea. With an ORM such as Hibernate it has a cost:

- Every loaded row stays managed. Each query in the loop may first **flush**, which checks all of them for changes, so the job gets slower with every row.
- On a flush Hibernate runs **inserts before deletes**, whatever order you wrote. Remove a row and add one with the same unique key, and the new row meets the old one.
- The transaction stays open while all the work is done, not only the writing.

With the plan made first, the transaction holds two steps: delete by id as a direct statement, then insert. The order is now yours.

</details>

<details><summary>When this is not enough</summary>

- `TRUNCATE` commits on its own in MySQL and Oracle, so a transaction does **not** protect it. Use `DELETE`, or load a second table and swap the names.
- The plan can be out of date by the time you write. If others change the table too, let only one load run at a time and keep a unique constraint.
- With millions of rows the plan does not fit in memory and one transaction is too long. Load a staging table, check it there, then swap.

</details>

<details><summary>How to spot it in a code review</summary>

- `deleteAll()` or `TRUNCATE` on a line above the code that reads the input.
- Deletes inside a loop and one insert after it.
- A reader that returns an empty list for "file missing", "sheet missing" and "no rows" alike.
- `findByX` used only to ask "is it there?". It throws if the table already holds two. Use `existsByX`.

**TRY:** find a loader you know. What is left in the table if the file is empty? And if row 500 of 1,000 is bad?

</details>

<details><summary>Test yourself</summary>

**Q:** In which order should a job replace a data set?
**A:** Read and validate the input, work out the changes with reads only, then delete and insert in one short transaction.

**Q:** The input file has no rows. What should a sync job do?
**A:** Stop with an error and change nothing. An empty input is far more often a fault than a wish to delete everything.

**Q:** Why can removing and re-adding the same unique key fail in Hibernate, although you delete first?
**A:** On a flush it runs inserts before deletes, so the new row meets the old one. Run the delete as a direct statement first.

**Q:** Why does a transaction not protect a TRUNCATE in MySQL?
**A:** TRUNCATE commits by itself, so there is nothing left to roll back.

</details>

**Related:** [lesson 15](15-untrusted-files.md), [lesson 28](28-short-transactions.md)

**Learned from:** Deepankar Sarkar (planning first, then one short write).
