# 38. One deposit, one order

**Problem.** Two orders cost 500. One bank transfer of 500 arrives. Both orders are marked as paid.

**Fix.** Record which order each transfer belongs to. The database allows only one. If the order fails, the transfer can be used again.

> **Remember:** One payment pays for one order, never two.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem in detail</summary>

A shop lets customers pay by bank transfer. The money does not arrive through your API. It appears later as a line on the bank statement, and a job has to work out which order it pays for. This is called **reconciliation**.

The simple job asks for each waiting order: "is there a deposit that fits?" Ana and Ben both order for 500. One deposit of 500 arrives. The job finds that it fits Ana's order, and a moment later that it fits Ben's. One payment, two parcels.

The matching rule was not the only problem. **Nothing remembered that the deposit had been used.**

</details>

<details><summary>The fix in detail</summary>

Give the deposit an owner, in its own table, and let the database decide:

```sql
CREATE TABLE deposit_claim (
  bank_reference VARCHAR(50) NOT NULL UNIQUE,
  order_id       BIGINT      NOT NULL,
  status         VARCHAR(20) NOT NULL      -- CLAIMED, RELEASED
);
```

1. Find a deposit that fits the order.
2. Insert the claim. If the unique constraint refuses it, somebody else has this deposit: look at the next one.
3. Only then mark the order as paid.

</details>

<details><summary>Three endings to plan for</summary>

- **The order fails after the claim.** The goods are sold out, say. Release the claim, or the customer's money belongs to a dead order and can never be used for the next attempt. Release it with a condition, `WHERE order_id = ? AND status = 'CLAIMED'`, so that you free only your own.
- **Nothing arrives.** Waiting orders need an end date. Choose it per payment method: a transfer takes hours, a cheque takes days.
- **"Not found" is not "not paid".** The statement may be late, or the call to the bank may fail. Keep waiting until the end date.

</details>

<details><summary>Two details worth copying</summary>

- **Keep the bank's own date.** The day the money counts from may differ from the day your job saw it, and interest and reports depend on the first.
- **One bad order must not stop the rest.** Catch the error for each order, log it, continue.

</details>

<details><summary>When this is not enough</summary>

- A reference must be unique in the way you store it. Cheque numbers repeat between accounts, so the key needs the account as well.
- Some deposits will fit no order. Give people a list of them. It is somebody's money.

</details>

<details><summary>How to spot it in a code review</summary>

- A job that matches external records to yours and has no table of what is already used.
- A search such as `existsByReference` before the insert, with no unique constraint behind it.
- A failure path that cancels the order and forgets the claim.

</details>

<details><summary>Test yourself</summary>

**Q:** Two orders fit the same deposit. What decides who gets it?
**A:** A unique constraint on the deposit's reference. The first insert wins and the other order keeps looking.

**Q:** The order fails after its deposit was claimed. What must happen?
**A:** Release the claim, so that the same money can pay for the next attempt.

**Q:** Why is a cheque number alone a poor unique key?
**A:** Different accounts use the same numbers. Combine it with the account.

</details>

**Run it:** `java labs/OneDeposit.java` · **Related:** [lesson 1](01-check-then-act.md), [lesson 4](04-idempotency.md)

**Learned from:** Sooraj KR (claiming each deposit once, and freeing it when the order fails).
