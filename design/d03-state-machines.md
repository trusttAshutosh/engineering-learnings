# D3. Designing a state machine

**Learned from:** Harini P (the table of allowed changes); Ashutosh Kumar (loop limits and transition rules).

**Builds on:** [lesson 3](../lessons/03-terminal-states.md)

## When you need one

A record has a `status`, more than one place changes it, and people ask "how did it get into this state?".

## Design it in this order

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

## Loops are allowed, endless ones are not

Rebooking is a real need. Count the laps **from the history** and set a limit for each loop. Moves to an end state are never blocked by it, so a record can always be closed.

## What to watch for

- **Two write paths.** The user path checks the table; the system path checks only "not finished". Sooner or later they disagree. If a system job may break the rules, make that an explicit, named permission.
- **Rules in two places**, for example end states in code *and* as a flag in a table. Pick one, or test that they match.
- **Status that mixes questions.** `APPROVED_SMS_SENT` holds two facts. Use two fields.
- **Unknown values from partners.** Map them to your own states at the border, and give "unknown" a defined meaning.
- **Concurrency.** The check in code needs a guard in the database: `UPDATE ... WHERE id = ? AND status = :expected`.

## Do you need a library?

A map and one service are enough for most business records. Look at a library or a workflow engine when you need timers, parallel branches or nested states. Check that it is maintained: Spring Statemachine's repository, for example, is now archived.

## Recall

**Q:** Why count loop laps from the history and not in a counter column?
**A:** The history already holds the truth. A counter is a second copy that can drift.

**Q:** What should be stored in the same transaction as a status change?
**A:** A history row with from, to, who, why and when, so that the record and its story cannot disagree.

**Q:** Which question should you ask about every state that is not an end state?
**A:** What moves a record out of it if no person ever does anything?
