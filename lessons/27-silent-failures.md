# 27. Failures nobody sees

**Problem.** A nightly job crashes at the start for weeks. Nothing is logged, so nobody knows.

**Fix.** Log every way the job can end. Raise an alarm when no success was seen today.

> **Remember:** Silence is not success.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem in detail</summary>

- A nightly job "ran" for weeks and did nothing. Its thread died on an `Error`, but the code caught only `Exception`. No log, no row in the history.
- An update returned **success** although one field was not changed. The code had decided to skip that step and wrote an info line.
- A request failed with "transaction silently rolled back". The real error had been caught and ignored five steps earlier.

</details>

<details><summary>The fix in detail</summary>

**1. Guard the outermost layer of every thread.** Log *anything* that ends it, with the job name. Pass on fatal JVM errors after logging.

```java
void runJob() {
    try { job.run(); }
    catch (Throwable t) {
        log.error("job {} ended", job.name(), t);
        history.failed(job, t);
        if (t instanceof VirtualMachineError e) throw e;
    }
}
```

This is the one place where catching `Throwable` is right.

**2. Record that something did *not* start.** A run that dies before its first database write needs a row as well.

**3. A skipped request is not a success.** If the caller asked for a change you will not make, say so. To protect existing callers, make the strict behaviour optional at first and switch it on where you know it is right.

**4. Do not swallow an error inside a transaction.** After a failed database call, or an exception that passed through a transactional method, the transaction may be marked "can only roll back". Catching the exception does not remove the mark, and the commit fails later with a message that names nobody. Catch it **outside** that transaction, or run the risky part in its own.

**5. Unwrap exceptions.** Proxies and async code put the real cause two or three levels down. Log the root cause's type and message.

**6. When an error is hard to place, first improve the message.** A change that only says *which step* set the rollback mark fixes nothing, and yet saves the next five investigations.

</details>

<details><summary>Alarm for absence</summary>

Errors can raise alarms. A job that does not run raises none, so also alert on **"no successful run in the last 26 hours"**.

</details>

<details><summary>How to spot it in a code review</summary>

- `catch` with only a log line, followed by a normal return.
- `if (notApplicable) return;` in code that somebody asked to do something.
- `executor.submit(...)` whose `Future` nobody reads: the exception stays in there.

</details>

<details><summary>Test yourself</summary>

**Q:** Why can a scheduled job stop without a log line although it has a catch block?
**A:** It catches Exception only. An Error, such as a missing class, passes through and ends the thread.

**Q:** You catch a database error inside a transaction and go on. Why may the commit still fail?
**A:** The transaction was already marked for rollback, and catching the exception does not remove that mark.

**Q:** Which alarm finds a job that never starts?
**A:** One on absence: no successful run within the expected time.

</details>

**Learned from:** Nitesh Kumar (recording every way a job can die); Abhishek Puranik (refusing to report a skipped change as success, and catching outside the transaction); Deepankar Sarkar (naming the step that caused a rollback).
