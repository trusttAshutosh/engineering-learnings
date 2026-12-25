# D2. Stored workflows

**Problem.** A long import stops when the server restarts. Nobody knows which steps are done.

**Fix.** Save the state of each step. After a restart, skip only the steps that succeeded.

> **Remember:** Progress in memory is lost. Progress in a table is not.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem</summary>

An import has five steps: read the file, validate, remove duplicates, assign, notify. The server restarts after step 3. Which steps have run? Is it safe to start again?

A request pipeline (D1) lives in memory and forgets. A **workflow engine** writes its progress down.

</details>

<details><summary>The design: four tables</summary>

| Definition (what should happen) | Run (what did happen) |
|---|---|
| `workflow`: code, active | `workflow_run`: status, trigger, started by |
| `workflow_step`: order, handler, settings | `workflow_run_step`: status, message, **unique key** |

The engine loads the steps, finds each handler by name, records `RUNNING`, runs it and records `SUCCESS` or `FAILED`.

</details>

<details><summary>The part that matters: the step key</summary>

Each step gets a key built from the **business input**: `import:validate:file:381`. A unique constraint protects it. Start the same file again and finished steps are skipped.

Choose the key with care:

- Built from the file id: a repeat is recognised.
- Built from the run id: every run is new, and nothing is protected.

</details>

<details><summary>What to watch for</summary>

- **What does the key say about a failed step?** If any existing row means "skip", a step that **failed** is skipped on the next run too, and the run looks successful. Skip only on `SUCCESS`; let `FAILED` be claimed again.
- **`RUNNING` for ever.** If the server dies, nobody changes the row. You need a time limit and something that looks for old rows.
- **The gap.** A step does its work and the server dies before `SUCCESS` is stored. It will run again, so **each handler must be idempotent as well**. No engine can remove this gap for calls to other systems.
- Catching a duplicate-key error *inside* the transaction that caused it: that transaction can only roll back. Catch it outside.

</details>

<details><summary>Build or buy?</summary>

Write your own for a few short, linear, internal jobs. Take a ready engine when you need waits of days, branches, versions of running workflows, or compensation.

</details>

<details><summary>Test yourself</summary>

**Q:** Why build a step key from the file id and not the run id?
**A:** A second run has a new run id, so nothing would be recognised as already done.

**Q:** A step row exists with status FAILED. Should a re-run skip it?
**A:** No. Only SUCCESS may be skipped. Otherwise the failed work is never done and the run still looks fine.

**Q:** Why must handlers be idempotent even with a workflow engine?
**A:** The server can die after the work is done but before that is recorded, so the step runs again.

</details>

**Run it:** `java labs/ResumableWorkflow.java` · **Deeper:** [study K, Temporal](../open-source/k-temporal.md)

**Learned from:** Deepankar Sarkar (storing definitions and runs); Ashutosh Kumar (making runs safe to continue).
