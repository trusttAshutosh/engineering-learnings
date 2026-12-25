# 1. Two requests, one winner

**Problem.** A customer double-clicks "Pay". Both requests check "already paid?" and both see "no". The customer pays twice.

**Fix.** Add a UNIQUE constraint on the order id. The database accepts the first payment and refuses the second.

> **Remember:** Checking first is not enough. Let the database pick the winner.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem in detail</summary>

```text
row = find(orderId)          // both requests: "no row"
if (row == null) {
    callPaymentProvider()    // both call
    insert(orderId)          // both insert
}
```

Two requests at the same moment both pass the check. The provider is called twice and there are two rows. The visible failure often comes much later: a lookup that expects one row throws "query did not return a unique result" on every later request.

A slow external call between the check and the write makes the gap seconds wide, so a double click is enough.

</details>

<details><summary>The fix in detail</summary>

**First choice: a unique constraint.** The database decides the winner; the loser catches the duplicate-key error.

**When a unique key cannot be added yet** (duplicates already exist): claim first, then do the work.

1. No row: insert a claim row (`IN_PROGRESS`), **commit**, then count other rows for the key. If any exist, delete yours and back off.
2. Row exists: `UPDATE ... SET status='IN_PROGRESS' WHERE id=? AND status=<status I read>`. One updated row means you won. Zero means someone else did.
3. Only the winner calls the provider.
4. On failure, release the claim. On a crash nobody releases it, so let others take over a claim older than the longest possible call.
5. Before saving the result, check that the claim is still yours. Match on the exact claim timestamp or an owner id.

</details>

<details><summary>Why it works</summary>

Each claimer commits its insert before it looks. Whoever looks last must see the other row, so two winners are impossible. Both can lose, which is safe: they retry.

The conditional `UPDATE` works because the check and the write are a single statement, and the database serialises writes to one row.

</details>

<details><summary>When this is not enough</summary>

- The claim must commit in its own transaction. Inside an open transaction nobody else can see it.
- The look must read fresh data. Under `REPEATABLE READ`, an old snapshot hides the other row; use a new transaction or `READ COMMITTED`.
- If a timestamp identifies the claim, it must survive storage. A column with whole seconds drops your milliseconds and the "is it mine" check never matches.
- `synchronized` only helps inside one process, not across several servers.

</details>

<details><summary>How to spot it in a code review</summary>

- `if (find(...) == null) insert(...)` with no unique key behind it.
- `if (x.getStatus() == OPEN) { x.setStatus(TAKEN); save(x); }`
- An external call between a read and the write that depends on it.

</details>

<details><summary>Test yourself</summary>

**Q:** Why must the claim be committed before counting other rows?
**A:** Uncommitted rows are invisible to other transactions, so both requests would count zero others and both would win.

**Q:** What does "0 rows updated" mean in a conditional update?
**A:** The row was no longer in the state you read. Someone else changed it first, so you lost and must not continue.

**Q:** Why does a claim need an expiry?
**A:** A process can die while holding it. Without a takeover rule the record is stuck forever.

</details>

**Run it:** `java labs/ClaimRace.java`

**Learned from:** Ashutosh Kumar.
