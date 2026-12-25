# 32. Many items, one honest answer

**Problem.** You delete five files. Two do not exist. The answer says "success".

**Fix.** Decide first: all or nothing, or a result for each item.

> **Remember:** Done + failed + skipped must equal the total.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem in detail</summary>

A request deletes five documents. Two do not exist. The answer is "success". The caller cannot find out which three were deleted.

A job reports "10,000 rows, 0 failed", but 300 were read correctly and then could not be saved. Only reading errors were counted.

</details>

<details><summary>First decide: all or nothing, or each on its own?</summary>

| | All or nothing | Each on its own |
|---|---|---|
| Good for | Few items that belong together | Many independent items |
| Check | **Everything before** the first change | Each item when it is its turn |
| Answer | Yes, or no with **all** the wrong items | A result per item |

Mixing the two is the mistake. Never answer "success" for a part.

</details>

<details><summary>The fix in detail</summary>

- **Remove duplicates first,** in the order sent (`LinkedHashSet`). Otherwise "found 4 of 5" rejects a request that only repeated one id.
- **Name all the bad items at once.** Nobody likes to find five mistakes in five attempts.
- **Make the sum add up:** `total = done + failed + skipped`. If it does not, the report is wrong. Compute it at the end, only when every worker has finished.
- **Keep failed items** with their reason and enough data to try them again. After a successful retry, correct the counters.
- **Limit text to its column.** An error row that fails because the reason is too long loses the very thing you wanted to know.

</details>

<details><summary>When the partner answers per item</summary>

Bulk APIs, such as push notifications, return one result for each item. Keep the causes apart:

- *This address no longer exists* → delete it.
- *The whole batch could not be sent* → every item failed, but **no address is proven dead**. Delete nothing.

Cleaning up after a general failure can delete all your good data in one bad minute.

</details>

<details><summary>How to spot it in a code review</summary>

- A loop with `catch` and `log`, and then `return success`.
- A counter that is increased in one failure path only.
- A clean-up that runs on *any* error.

</details>

<details><summary>Test yourself</summary>

**Q:** What is the first decision for a bulk operation?
**A:** Whether it is all or nothing, or each item on its own. The checks and the answer depend on it.

**Q:** Which simple sum shows that a bulk report is wrong?
**A:** Total must equal done plus failed plus skipped.

**Q:** A whole batch of messages could not be sent. Why must you not remove those addresses?
**A:** The batch failed, not the addresses. Nothing proves that any of them is dead.

</details>

**Learned from:** Rohit Raman (all-or-nothing deletes, and an outcome for each message in a bulk send); Nitesh Kumar (counting rows that could not be saved); Anuradha Dhanakodi (keeping failed items out of the final save).
