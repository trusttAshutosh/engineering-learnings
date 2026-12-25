# 25. Reading very many rows

**Problem.** A job reads 100,000 rows page by page. Rows change while it runs, so it skips some.

**Fix.** Sort by id. Remember the last id and ask for the rows after it.

> **Remember:** Ask for "after id 500", not for "page 6".

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem in detail</summary>

A job reads 100,000 customers in pages: `LIMIT 1000 OFFSET 0`, then `OFFSET 1000`, and so on.

- **It gets slower.** For offset 90,000 the database walks over 90,000 rows and throws them away.
- **It skips people.** While page 1 is processed, some of its rows stop matching the filter. Everything moves up, and page 2 starts too late. Nobody notices.

</details>

<details><summary>The fix in detail</summary>

Remember where you were (**keyset paging**):

```sql
SELECT ... FROM customer WHERE active = 1 AND id > :lastId ORDER BY id LIMIT 1000
```

Each page starts directly at the right place in the index, and changes in earlier rows do not matter. The last id is also a **restart point** after a crash.

**If each row leaves the filter once it is handled,** you can simply ask for the first page again and again. Then fix a cut-off time once, at the start (`updated_on <= :startOfRun`), so that rows touched during the run do not come back. Watch out for a row that always fails: it stays on the first page and the job never ends. Limit the attempts.

Then, for each page:

- Load related data for the whole page at once with `IN (...)`, not per row.
- Read settings once per run.
- Limit the workers, and limit **separately** how many of them may use the database.
- Give the run a maximum time. Count what was not reached and **report the run as incomplete**.

**Files have the same problem.** Reading a whole spreadsheet into a list works in the test and runs out of memory with the real file. Read a row, collect a few hundred, save, forget them. Note that saving in parts means a failure can leave half a file, so record which rows are done.

</details>

<details><summary>When this is not enough</summary>

- The sort key must be unique. With `created_at`, add the id: `(created_at, id) > (:t, :id)`.
- No jumping to page 57. For a screen with few pages, offset is fine.
- New rows with a lower id than the current one are not seen.

</details>

<details><summary>How to spot it in a code review</summary>

- `PageRequest.of(page++, size)` in a job, above all one that changes the rows it selects.
- `findAll()` or `readAll()` on data that grows.

</details>

<details><summary>Test yourself</summary>

**Q:** Why can OFFSET paging skip rows in a job that updates the rows it reads?
**A:** Processed rows no longer match the filter, the rest move forward, and the next offset jumps over some of them.

**Q:** What does a keyset query use in place of an offset?
**A:** The last key of the previous page: WHERE id > :lastId ORDER BY id LIMIT n.

</details>

**Run it:** `java labs/KeysetPaging.java` · **Related:** [lesson 13](13-n-plus-one.md)

**Learned from:** Deepankar Sarkar (keyset pages and bounded workers); Abhishek Puranik (reading CSV files as a stream); Suchorita Podder (reading spreadsheets as a stream); Chandu T (replacing a query per row with one query); Kavya L (dropping the offset and fixing the cut-off time once per run).
