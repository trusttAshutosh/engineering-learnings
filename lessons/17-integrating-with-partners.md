# 17. Working with systems you do not control

**Learned from:** Ashutosh Kumar.

## What goes wrong

- The specification says `customer_name`, the test system sends `customerName`, production sends an empty string.
- "Nothing found" arrives as an **error** with a text message.
- HTTP 200 carries a failure in the body.
- When their gateway fails, your code shows their raw JSON or internal URL to the customer.
- Even whitespace matters: one endpoint rejects a document, a later official sample needs the opposite format.

## What works

**Keep them at the edge.** One adapter translates their format into your own types. No other class knows their field names or codes. When they change, one file changes.

**Classify outcomes** rather than passing codes around:

| Outcome | What you do |
|---|---|
| Success | Continue |
| Business refusal ("not eligible") | Tell the user, do not retry |
| Empty result | A normal, empty answer |
| Technical failure | Try later; the status stays unknown |
| Reply you do not recognise | Treat as a failure and log it; never assume success |

**Two messages for each error:** the full detail in the log, a safe sentence for the user. Never fall back from "no message field" to "show the whole body".

**Test against real samples.** Save real responses, with personal data removed, as fixtures. A contract test compares the exact request you send. Build a small stand-in for the partner that can also answer slowly, wrongly and with nothing.

**Correlate.** Send a unique reference per attempt, store it, and accept callbacks only when they match it. Decide which reference is yours and which is theirs, and name the columns that way.

**Write down** which sample or mail a format came from. When two sources disagree, the date matters.

## Spot it in review

- Partner field names or codes outside the adapter.
- `response.getStatus() == 200` as the only check for success.
- An exception message built from a response body.

## Recall

**Q:** What should an unknown response code do?
**A:** Count as a failure and be logged. Assuming success creates records for things that never happened.

**Q:** What is the benefit of one adapter per partner?
**A:** Their names and quirks stay in one place, so a change on their side is one change on yours.
