# D8. Scheduled work

**Learned from:** Deepankar Sarkar (asynchronous job runs); Ashutosh Kumar (rechecking in tiers).

**Builds on:** [lesson 6](../lessons/06-pace-dont-reject.md), [study A](../open-source/a-shedlock.md)

## The design: separate *when* from *what*

A small scheduler service owns the timetable and history. The services own the work.

```text
scheduler --start(jobId, runId)--> orders service   "accepted" at once
                                        | works for 20 minutes
scheduler <--message: done or failed----+
```

- The start call returns at once, so its timeout has nothing to do with the length of the job.
- The end is **reported as an event** with the run id.
- One screen shows every job, its last run and its result.

The simpler version, `@Scheduled` inside each service, is fine for small jobs. It then needs a lock across servers, and its history is spread over many logs.

## Inside the job

- **One run at a time.** If the previous one is still working, skip.
- **Few workers, on purpose.** Match them to what the slowest dependency allows.
- **Select what is due**, not everything. Check new records often and old ones rarely. Tiers like this can remove most calls with little delay where it matters.
- **One bad record must not stop the rest.** Catch it, count it, continue.
- **Oldest first**, or a job that never finishes will always leave out the same records.

## What to watch for

- **"Finished" is not "worked".** If one group fails and the loop goes on, the total must not simply say success. Report done, failed and skipped, and raise an alert on failures.
- **The done message is lost**, or the server dies. The run stays "running". The scheduler needs a time limit for each job.
- **Everything at midnight.** Spread the start times.
- **Changing the interval.** A 24-hour rule in a job that runs every 2 hours really means "24 to 26 hours".

## Recall

**Q:** Why should starting a long job return at once?
**A:** Otherwise the caller's timeout limits the job, and a timeout says nothing about whether it still runs.

**Q:** A job handles ten groups and one fails. What should the result say?
**A:** Partly failed, with counts of done, failed and skipped. Success would hide it.
