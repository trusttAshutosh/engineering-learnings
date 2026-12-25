# D3. State machines

**Problem.** An order has a status, and many places change it. Nobody can say how it got there.

**Fix.** Write a table of allowed changes. One method checks it and keeps a history.

> **Remember:** List the allowed status changes. Refuse all others.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>When you need one</summary>

A record has a `status`, more than one place changes it, and people ask "how did it get into this state?".

</details>

<details><summary>Design it in this order</summary>

1. **List the end states first**, such as `DELIVERED`, `CANCELLED`, `EXPIRED`. Several endings are normal, since reports need to tell them apart.
2. **Write the transitions as a table**, not as `if` statements spread over the code.

   | From | Allowed next |
   |---|---|
   | `NEW` | `ASSIGNED`, `CANCELLED` |
   | `ASSIGNED` | `VISIT_BOOKED`, `UNREACHABLE`, `CANCELLED`, `EXPIRED` |
   | `UNREACHABLE` | `VISIT_BOOKED`, `CANCELLED`, `EXPIRED` |

3. **Check every open state for a way out** that needs no human, such as an expiry job. A state without one collects forgotten records.
4. **Give it one owner.** One method changes the status, and in the same transaction it adds a **history row**: from, to, who, why, when.
5. **Name what each move needs.** `VISIT_BOOKED` needs a date. Leaving it clears that date. Keep these rules beside the table.

</details>

<details><summary>Loops are allowed, endless ones are not</summary>

Rebooking is a real need. Count the laps **from the history** and set a limit for each loop. Moves to an end state are never blocked by it, so a record can always be closed.

</details>

<details><summary>What to watch for</summary>

- **Two write paths.** The user path checks the table; the system path checks only "not finished". Sooner or later they disagree. If a system job may break the rules, make that an explicit, named permission.
- **Rules in two places**, for example end states in code *and* as a flag in a table. Pick one, or test that they match.
- **Status that mixes questions.** `APPROVED_SMS_SENT` holds two facts. Use two fields.
- **Unknown values from partners.** Map them to your own states at the border, and give "unknown" a defined meaning.
- **Concurrency.** The check in code needs a guard in the database: `UPDATE ... WHERE id = ? AND status = :expected`.

</details>

<details><summary>Do you need a library?</summary>

A map and one service are enough for most business records. Look at a library or a workflow engine when you need timers, parallel branches or nested states. Check that it is maintained: Spring Statemachine's repository, for example, is now archived.

</details>

<details><summary>Test yourself</summary>

**Q:** Why count loop laps from the history and not in a counter column?
**A:** The history already holds the truth. A counter is a second copy that can drift.

**Q:** What should be stored in the same transaction as a status change?
**A:** A history row with from, to, who, why and when, so that the record and its story cannot disagree.

**Q:** Which question should you ask about every state that is not an end state?
**A:** What moves a record out of it if no person ever does anything?

</details>

**Related:** [lesson 3](../lessons/03-terminal-states.md)

**Learned from:** Harini P (the table of allowed changes); Ashutosh Kumar (loop limits and transition rules).
