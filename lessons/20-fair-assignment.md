# 20. Sharing work fairly

**Problem.** A job gives 100 tasks to a team. It counts open tasks once, at the start, so one person gets everything.

**Fix.** Give each task to the person with the fewest. Count the ones you have just given out.

> **Remember:** Give each task to the least busy person, and count again.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem</summary>

Tasks must be shared among people. Each person covers some areas, may hold at most `cap` open tasks and already has some.

</details>

<details><summary>The algorithm</summary>

Oldest task first. Among the people who cover its area and are below the cap, choose the one with the **fewest open tasks**; break ties by the lowest id. This is often called water-filling: the lowest level rises first.

- The tie-break makes results repeatable, so you can test and explain them.
- Count the tasks you assign **during this run**. The loaded numbers are out of date after the first assignment. Forgetting this gives one person everything.
- Scanning all candidates costs O(tasks x people), which is fine for hundreds. A heap reduces it to O(tasks x log people).

</details>

<details><summary>The parts around it</summary>

- **One run at a time** per group, through a shared lock, or two runs give the same task twice.
- **Check the cap again when saving**, inside the transaction and with the rows locked. An administrator can assign by hand in between.
- If the save reports "cap reached", exclude that person and try the next.
- **Commit each task separately.** One failure should not undo the other 400.
- No one available is a normal result: mark the task as waiting and pick it up next run.
- A task that somebody gave back should not return to the same person at once.
- Report totals: assigned, waiting, skipped.

</details>

<details><summary>When this is not enough</summary>

Greedy is not always optimal. If Asha covers areas 1 and 2 and Ben only area 1, giving Asha an area 1 task can leave an area 2 task unserved. If that matters, choose the person with the fewest other options, or solve it as a matching or max-flow problem. Explainable and good is often the better product.

</details>

<details><summary>Test yourself</summary>

**Q:** Why keep an in-memory count of tasks assigned in this run?
**A:** The loaded counts are a snapshot. Without adding your own assignments, the same person stays the lowest and receives everything.

**Q:** Why check the cap again when saving, although the selection checked it?
**A:** Something else, such as a manual assignment, may have used the last place in between. It is lesson 1 again.

</details>

**Run it:** `java labs/FairAssign.java`

**Learned from:** Ashutosh Kumar.
