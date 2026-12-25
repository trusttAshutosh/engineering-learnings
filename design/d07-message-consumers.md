# D7. Reading messages safely

**Problem.** One message keeps failing, and everything behind it waits.

**Fix.** Try a few times. Then put it aside in a separate list and go on.

> **Remember:** Someone must own the list of failed messages.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>First decision: when do you confirm?</summary>

- **Confirm, then process:** a crash loses the message (*at most once*).
- **Process, then confirm:** a crash repeats it (*at least once*).

Choose the second for business data and make processing idempotent.

</details>

<details><summary>A consumer that survives bad days</summary>

1. Read a batch, process it, then commit.
2. On an error, try again a **limited** number of times with a pause.
3. Still failing: send the messages to a **dead-letter topic**, then commit so that the others can move on.
4. If the dead-letter write fails too, do **not** commit.

A useful dead letter holds the original message, topic and position, the error, the number of attempts and a **category**: *temporary* (timeout: replay it) or *permanent* (bad data: fix it first). When unsure, say *unknown*. A wrong "safe to replay" does damage.

Limit the speed of dead letters as well. When a database is down, everything fails, and you do not want a million of them.

</details>

<details><summary>What to watch for</summary>

- **"Not committed" does not mean "delivered again now".** A running Kafka consumer keeps its own position and reads on. Its next successful commit then covers the failed messages, and they are gone. To repeat them you must **seek back** to the first failed position.
- **A batch retry repeats its successes.** If message 7 of 10 fails, 1 to 6 run again.
- **Dead letters nobody reads** are lost data with better storage. Someone must own them, with an alert and a replay tool.
- **Slow processing looks like death.** If the time between reads is too long, the broker gives the partition to someone else, and both work on it. Count retries and pauses in that time.
- **Order** holds only inside one partition. Use the business id as the key.
- **Stopping:** finish the batch, commit, then leave.

</details>

<details><summary>Queue or direct call?</summary>

Use a direct call if the user needs the answer now. Use a message if the work may happen later, several systems care, or the receiver may be down.

</details>

<details><summary>Test yourself</summary>

**Q:** A consumer fails, does not commit and keeps reading. Will it see the message again?
**A:** Not by itself. Its position has moved on and the next commit covers it. It must seek back, or be restarted before that.

**Q:** What must be true before you commit a failed message?
**A:** It is safely stored somewhere else, such as a dead-letter topic.

**Q:** Why sort dead letters into temporary and permanent?
**A:** Temporary ones can be replayed as they are. Permanent ones fail again until the data or code is fixed.

</details>

**Related:** [lesson 4](../lessons/04-idempotency.md) · **Deeper:** [study J, Kafka](../open-source/j-kafka.md)

**Learned from:** Deepankar Sarkar (retries and dead-letter topics).
