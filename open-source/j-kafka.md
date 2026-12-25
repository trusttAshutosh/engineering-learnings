# J. Kafka: spotting a repeat

**Problem.** A message is saved, but the reply is lost. The sender sends it again.

**Fix.** Number the messages. If a number was seen before, store nothing and answer "saved".

> **Remember:** A repeat deserves the same answer, not an error.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The idea</summary>

A producer sends a batch. The broker stores it, but the reply is lost. The producer sends again. Without protection the data is there twice.

So each producer has an **id**, and numbers its records for each partition: 0, 1, 2... The broker compares:

| The number is | It means | The broker |
|---|---|---|
| last + 1 | Next in line | Stores it |
| the same range as a recent batch | A repeat | Stores nothing, and **answers as if it had just stored it** |
| anything else | Something is missing | Refuses it |

</details>

<details><summary>What to notice</summary>

- **A repeat gets the original answer**, not an error. The sender only wanted to know whether its data is safe. Your own idempotent API should do the same.
- **Bounded memory.** The broker keeps only the last five batches per producer. Because the numbers are ordered, it needs no list of all ids. With random keys you would.
- **Gaps are errors.** A random key can show "seen before". A sequence can also show "something was lost".
- **An epoch stops old senders.** When a producer is replaced, the new one has a higher epoch, and the broker refuses the old one if it wakes up. This is called *fencing*. It is the answer to the problem in [lesson 5](../lessons/05-timeouts-retries-locks.md), where a lock expires while its owner still works.
- **Error messages carry the facts:** the producer, the partition, the number that came and the expected one.

</details>

<details><summary>The limit</summary>

This covers the way **from producer to broker**. It does not stop your code from calling `send` twice, nor your consumer from processing twice. "Exactly once" always has a border. Ask where it is.

</details>

<details><summary>Try it</summary>

Add an `epoch` column to a job lock. Each new owner adds one, and each write says `WHERE epoch = :mine`. What happens to an owner that slept too long?

</details>

<details><summary>Test yourself</summary>

**Q:** What can a sequence number detect that a random idempotency key cannot?
**A:** Gaps. A jump shows that something was lost or came out of order.

**Q:** What is fencing?
**A:** Each new owner gets a higher number, and the resource refuses writes with a lower one. A late old owner can do no harm.

**Q:** What should a server answer to a repeated request that already succeeded?
**A:** The original success, so that the caller knows its work is done.

</details>

<details><summary>Who wrote it, and where to read the code</summary>

**Main author of the original class:** [Jason Gustafson](https://github.com/hachikuji), later moved to Java and extended by many · **Builds on:** [lesson 4](../lessons/04-idempotency.md), [D7](../design/d07-message-consumers.md)

**Read:** `checkSequence` in [ProducerAppendInfo](https://github.com/apache/kafka/blob/55a5fe349294668350a43ddf823064c01647ac10/storage/src/main/java/org/apache/kafka/storage/internals/log/ProducerAppendInfo.java), then `findDuplicateBatch` in [ProducerStateEntry](https://github.com/apache/kafka/blob/55a5fe349294668350a43ddf823064c01647ac10/storage/src/main/java/org/apache/kafka/storage/internals/log/ProducerStateEntry.java)

</details>
