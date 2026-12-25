# 24. A cache can be wrong

**Problem.** A sign-up fails, but the phone number stays in the cache. For an hour the customer reads "number already used".

**Fix.** Make decisions from the database. Use the cache only for speed.

> **Remember:** A cache is a copy, and copies get old.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem in detail</summary>

**Case 1.** Registration says "this phone number is taken", yet the table has no such row. An earlier attempt wrote the number to the cache, then failed and **rolled back**. The database forgot it; the cache did not. Every retry was refused for an hour.

**Case 2.** A value is needed in step 4 and was kept only in the cache since step 1. After 60 minutes it is gone, and customers who took a break get an error.

**Case 3.** A reader loads old data. A writer updates the row and clears the cache. Then the slow reader stores its **old** copy, which stays until it expires.

</details>

<details><summary>The fix in detail</summary>

- **Decisions read the database**: is it unique, is it allowed, is there enough money? A cache may speed up the display.
- For uniqueness, let a **unique constraint** have the last word. A search, even in the database, can miss a parallel request.
- **Change the cache after the commit**, never inside the transaction.
- **Prefer removing an entry to writing it.** The next reader loads the committed value.
- If losing it would break the process, it is **data**: store it in the database.
- Every entry gets an expiry time. It limits how long any mistake can live.

**For case 3,** a writer can leave a short-lived "just changed" marker when it clears the entry. A reader checks the marker before *and after* storing, and removes its copy if it finds one. Do this only where old data really hurts. Usually a short expiry is enough.

</details>

<details><summary>Ask before adding a cache</summary>

1. How old may this value be?
2. Who removes it when it changes, on **every** path that writes?
3. With a cache inside each server: what do the other servers see?
4. What happens when the cache is empty or down?

If nobody can answer 1, measure first. An index may be all you need.

</details>

<details><summary>How to spot it in a code review</summary>

- A cached method used in a validation.
- A cache write inside a transaction.
- A process that reads something back from the cache with no other source.

</details>

<details><summary>Test yourself</summary>

**Q:** How can a cache contain something the database never committed?
**A:** It was written inside a transaction that rolled back later. The cache does not take part in the rollback.

**Q:** How do you tell cache from data?
**A:** If the process fails when the entry disappears, it is data and belongs in the database.

**Q:** A writer clears the cache, and yet an old value stays there. How?
**A:** A reader had loaded the old value before the change and stored it after the clearing.

</details>

**Learned from:** Abhishek Puranik (deciding from the database, and moving needed data out of the cache); Deepankar Sarkar (the marker that stops old data returning to the cache).
