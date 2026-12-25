# 13. One query, not one per row

**Problem.** A page loads 50 orders, then asks the database once for each customer. That is 51 queries.

**Fix.** Collect the ids and load all customers with one query.

> **Remember:** A query inside a loop is slow with real data.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem in detail</summary>

Login is slow. The code loads a user's addresses, then for each address its area, then each parent of that area, then each parent's level. Each query takes 2 ms and looks innocent. Together there are 40 of them.

```text
1 query for the list + N for the details  =  N + 1
```

It is invisible in tests with one row, and grows with real data.

</details>

<details><summary>The fix in detail</summary>

Collect ids, load them in one query, look them up in a map.

```java
Set<Integer> ids   = addresses.stream().map(Address::areaId).collect(toSet());
Map<Integer, Area> areas = repo.findAllById(ids).stream().collect(toMap(Area::id, a -> a));
for (Address a : addresses) use(areas.get(a.areaId()));
```

For a tree whose rows store their path (`1.14.203`), two rounds are enough: load the leaves, read all ancestor ids from the paths, load those together.

Alternatives: a `JOIN`, a fetch join or batch size in the ORM, or a cache for data that rarely changes.

</details>

<details><summary>What changes when you batch</summary>

- `findAllById` returns **no error for missing ids and no promised order**. The old code failed on a missing row; the new one gets `null` from the map. Decide what should happen.
- An empty id list can produce invalid SQL (`IN ()`). Return early.
- Very long `IN` lists need chunks.

</details>

<details><summary>Prove it</summary>

Count queries before and after, using SQL logging or a test that asserts the count. Time on a laptop, next to the database, hides the problem. Across a network each round trip costs more.

</details>

<details><summary>How to spot it in a code review</summary>

- A repository or HTTP call inside a `for` or a `stream().map`.
- A lazy getter used in a loop or while building JSON.

</details>

<details><summary>Test yourself</summary>

**Q:** Why do small tests miss N+1?
**A:** With one or two rows the extra queries are too few to notice. The cost grows with the data.

**Q:** Name two behaviours that change when findById in a loop becomes findAllById.
**A:** Missing ids are silently absent, and the result order is not guaranteed.

</details>

**Run it:** `java labs/NPlusOne.java`

**Learned from:** Ashutosh Kumar.
