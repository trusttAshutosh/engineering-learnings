# 21. A timeout is not a failure

**Learned from:** Deepankar Sarkar (separating "not sent" from "unknown", and never resending writes); Akshay Kulkarni (asking for the status after a timeout).

**Builds on:** [lesson 4](04-idempotency.md), [lesson 5](05-timeouts-retries-locks.md)

## What goes wrong

You ask a partner to send 5,000. After 30 seconds: read timeout. The code marks the payment `FAILED` and the customer tries again. The partner had completed the first one. The money is sent twice.

## What works

Sort every error by one question: **could the request have arrived?**

| What happened | Meaning | Action |
|---|---|---|
| Connection refused, unknown host | It was not sent | Safe to retry |
| Read timeout, connection cut after sending, gateway 502/504 | **Unknown** | Mark `PENDING`, ask for the status |
| A clear refusal by the partner | Failed | Show it |

For an unknown outcome:

- Keep the claim, so that nobody can start a second attempt.
- Use a **status enquiry** with your own reference. Asking is safe; sending again is not.
- If no answer comes within a set time, hand it to a person as a named case.
- Tell the user "we are checking", not "failed".

Treat reads and writes differently. A read may be cut short and repeated. **A write should not be cut short to save time**, because every early timeout creates another unknown.

## Check your library

HTTP clients may retry on their own. One popular client's default sends *any* method again after a 429 or 503, and `PUT` and `DELETE` after some connection errors. If you did not choose the retry rule, look it up and set it yourself: for example only `GET`, once.

## Limits

This needs a partner with a status enquiry or an idempotency key. If they have neither, reconcile with their daily report.

## Spot it in review

- `catch (Exception e) { status = FAILED; }` around a call that changes something.
- One exception type for "could not connect" and "no answer".
- A retry around a payment, a message or an order.

## Recall

**Q:** Which two timeouts must never be handled alike, and why?
**A:** A connect timeout means nothing was sent, so a retry is safe. A read timeout means the work may have been done.

**Q:** A payment call times out while reading. What do you store and do next?
**A:** Store PENDING, keep the claim so that no second attempt starts, and ask for the status with your reference.

**Q:** Why not simply shorten the timeout of slow writes?
**A:** Each write you cut off turns into an unknown outcome that someone has to resolve.
