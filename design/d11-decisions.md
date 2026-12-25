# D11. Making decisions

**Problem.** A year later, someone "simplifies" your design and brings the old problem back.

**Fix.** Write one page: what you chose, what you refused, and what it costs.

> **Remember:** Write down why, or someone will undo it.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>Think in five questions</summary>

Ask them of any design, including one that was generated for you:

1. **What are we really solving**, and how big is it? (requests per second, rows, users, growth)
2. **Who owns each fact?** One owner for each piece of data. Everything else is a copy, and copies can be old.
3. **What if this step fails, runs twice, or is slow?** Ask it for each arrow in the drawing.
4. **How will we know that it is broken?** Which number, which alert?
5. **How do we undo it?**

If you cannot answer 3, you have drawn the happy path and not yet a design.

</details>

<details><summary>Do the arithmetic</summary>

Rough numbers decide many debates. 50,000 records at 5 calls per second is **2.8 hours**. If the job must run every two hours, no code style will save it. You need fewer calls or a higher limit.

</details>

<details><summary>Where should the answer come from?</summary>

A common design question is reading a status that another system owns. A good order is: **final result stored here**, then **recent cache**, then **ask the owner**. Record which source answered, or you will not be able to explain a wrong value. A page that only shows progress may use older data than a step that acts on it.

</details>

<details><summary>Write it down (one page)</summary>

```text
Title:      Close the order first, upload the document afterwards
Context:    The partner's upload is slow and fails about once a day.
Decision:   Commit the close. Upload later, with a retry job.
Rejected:   Upload inside the transaction. A slow partner would hold our connections.
Costs:      A closed order may lack its document for some hours. Needs a report.
Revisit if: The partner offers a queue.
```

**Rejected** and **Costs** are the valuable lines. In a year, someone will want to "simplify" this. A comment in the code can do the same job: say **why the obvious option is missing**.

Write down what you deliberately left out, too: "no rule yet for which status may follow which, because nobody owns that list". It is honest, and the next person knows where to continue.

</details>

<details><summary>In a design discussion</summary>

- State the trade-off, not just the choice: "I chose X. It costs us Y, which is fine because Z."
- Begin simple, then say what would make you change it.
- "I don't know; I would measure it like this" is a strong answer.

</details>

<details><summary>Test yourself</summary>

**Q:** Which two parts of a decision record are most useful later?
**A:** The rejected options with reasons, and the costs you accepted.

**Q:** 50,000 records, 5 calls per second: how long does it take?
**A:** 10,000 seconds, about 2.8 hours.

**Q:** Which question shows that a design covers only the happy path?
**A:** For each step: what if it fails, runs twice, or is slow?

</details>

**Learned from:** Ashutosh Kumar (asking the owner of a decision, with a cache).
