# D5. A second person approves

**Problem.** One person asks for a refund and another must approve it. Every feature needs the same thing.

**Fix.** Store the request. Run it only after someone else says yes.

> **Remember:** The one who asks must not be the one who approves.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem</summary>

One person may prepare a change (a new price, a refund, a new agent) but another must approve it. Every feature needs this, and nobody wants to build it ten times.

</details>

<details><summary>The design: store the request, run it later</summary>

A generic approval service does not know what a refund is. It stores the **call that would do the work**:

| Field | Example |
|---|---|
| target | `createRefund`, version 1 |
| payload | the JSON the maker sent |
| status | `PENDING`, `NEEDS_INFO`, `APPROVED`, `REJECTED` |
| created by, assigned to | user, or permission |

On approval it calls the target with that payload. This is the **command pattern**: an action kept as data. One service then serves every feature.

</details>

<details><summary>Rules to include</summary>

- **The checker is not the maker.** Check it on the server when approving. Hiding the row in the list is only convenience.
- Check the **permission** at approval time, not only when the task was assigned.
- Pass on both names: who asked, and who approved.
- Validate **when submitting** as well, so that the checker does not receive something that can never work.

</details>

<details><summary>What to watch for</summary>

- **Two approvals at once.** Both read `PENDING`, both call the target. Claim first: `UPDATE ... SET status='APPROVING' WHERE id=? AND status='PENDING'`, and go on only if one row changed.
- **The target succeeds and saving `APPROVED` fails.** The task looks open, and a second approval does the work again. Send the approval id as an **idempotency key** and let the target refuse repeats.
- **The world changed.** Approval comes three days later. Store the version of the record that the maker saw, and compare it.
- **Old payloads.** A pending request may be older than your last release. Keep the version, and keep accepting it.
- **What did the checker see?** Store the old and the new values, or the approval means little in an audit.

</details>

<details><summary>Test yourself</summary>

**Q:** Which pattern lets one approval service serve every feature?
**A:** The command pattern. It stores the target and payload as data and runs them after approval.

**Q:** How do you stop two checkers from executing one request twice?
**A:** Claim it with a conditional UPDATE from PENDING, and pass the approval id as an idempotency key.

</details>

**Learned from:** Darpan Solanki (storing the request as a command); Anand Parmar (the check that maker and checker differ).
