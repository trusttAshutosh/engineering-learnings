# 3. Terminal states must be protected

**Learned from:** Ashutosh Kumar.

## What goes wrong

An order is `REJECTED`. A minute later the customer reopens the page, the page calls "initialise" again, and that code sets `status = PENDING` without looking. Reports now show a finished order as still open, and its reference number no longer matches the one the partner has.

Nothing crashed. A correct write was undone by a harmless-looking one.

## What works

Give the status field **one owner** that knows the legal transitions, and send every write through it.

```java
static boolean canMove(Status from, Status to) {
    boolean terminal = from == SUCCESS || from == REJECTED;
    return !terminal || from == to;
}
```

- If the move is not allowed, keep the **whole outcome** (status, code, description). Half-updated outcomes are worse than old ones.
- Log the blocked write with current, requested and caller. That line tells you which screen or job misbehaves.
- Decide which states are really final. A `FAILED` that may be retried is not.
- Side effects follow the same rule: do not create a new external reference for a finished record.

To make it safe under concurrency, put the rule in the write: `UPDATE ... WHERE id=? AND status NOT IN ('SUCCESS','REJECTED')`.

## Related: loops

Non-terminal states can loop for ever (reschedule, reassign, reschedule). Limit how often a record may pass through a loop, and do not hand work straight back to the person who just gave it up.

## Spot it in review

- `setStatus(...)` called from many classes.
- "Initialise" or "create or update" code that sets a status unconditionally.
- An endpoint that a page calls on every load and that writes something.

## Recall

**Q:** Why keep status, code and description together when a write is blocked?
**A:** They describe one outcome. Updating only some of them leaves a record that contradicts itself.

**Q:** Is an in-memory transition check enough?
**A:** Not under concurrency. Another request can finish the record between your read and your write, so the condition belongs in the UPDATE.
