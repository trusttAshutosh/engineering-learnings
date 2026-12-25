# D4. Moving money

**Problem.** A balance is wrong, and nobody can find out why.

**Fix.** Never just change a balance. Record what leaves one account and what enters another. Both must be equal.

> **Remember:** Every plus needs a minus.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The idea: double entry</summary>

Money is never "added". It **moves**. Each transaction has entries that sum to zero:

| Account | Entry |
|---|---:|
| Customer wallet | -100.00 |
| Merchant | +98.00 |
| Fee income | +2.00 |
| **Sum** | **0.00** |

If the sum is not zero, refuse the transaction. This one rule catches a whole family of bugs.

</details>

<details><summary>The usual shape</summary>

- `transaction`: one row per business event, with the **caller's reference number**.
- `entry`: account, debit or credit, amount, **balance after**. Entries are only added, never changed. A mistake is corrected by a reversing transaction.
- `balance`: one row per account, a fast copy of the sum of its entries.
- **Rules as data:** which accounts and fees apply to a transaction type is kept in tables, so a new product needs no new code.
- **Trial mode:** run validation, fees and limits, show the result, save nothing.

</details>

<details><summary>Order of the steps</summary>

1. Check input and work out the fees and entries.
2. Insert the transaction. A **unique constraint** on client + reference stops duplicates.
3. Lock the balance rows, **always in the same order** (for example by account number), or two transfers can deadlock.
4. Check funds, write the entries, update the balances.
5. Commit.

Take the locks **as late as possible**, and do nothing slow after them.

</details>

<details><summary>What to watch for</summary>

- **Looking for a duplicate is not preventing one.** "Select by reference, fail if found" lets two simultaneous requests through. Let a **unique** constraint decide.
- **A remote call after the lock** makes everyone who uses that account wait for it. Reserve the limit before locking, and release it if the posting fails.
- **Hot accounts.** Every sale touches the fee account, so all sales queue there. Common answers: post to it in batches, or split it into several sub-accounts.
- **Floating point.** Use decimals with a fixed scale or whole minor units, and define rounding once.
- **Two dates.** When it was booked and the date it counts from are different facts.

</details>

<details><summary>Prove it</summary>

Run a daily job: entries of each transaction sum to zero, and each balance equals the sum of its entries. Then compare with the partner's file. Reconciliation finds what tests do not.

</details>

<details><summary>Test yourself</summary>

**Q:** Which check must hold for every ledger transaction?
**A:** Its debits and credits sum to zero.

**Q:** A table has a normal index on the reference number and the code looks for duplicates first. Is it safe?
**A:** No. Two requests can both find nothing. It needs a unique constraint.

**Q:** Why lock accounts in a fixed order?
**A:** If A to B locks A first and B to A locks B first, each waits for the other. One common order prevents that.

</details>

**Run it:** `java labs/DoubleEntry.java`

**Learned from:** Prabhav Sachin Sunil (posting rules kept as data); Deepankar Sarkar (trial mode).
