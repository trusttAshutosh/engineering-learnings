# D1. Request pipelines

**Problem.** A system has hundreds of APIs, and each checks, saves and logs in its own way.

**Fix.** Build each API as a list of small steps. One engine runs them all the same way.

> **Remember:** Write the common steps once, and every API gets them.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem</summary>

A system has hundreds of APIs. All of them validate, check permissions, load data, apply rules, save, audit and reply. Written freely, each does it a little differently.

</details>

<details><summary>The design</summary>

An engine runs every request the same way. Each API is a **list of small steps**, often kept in configuration:

```xml
<request name="placeOrder">
  <validate field="quantity" min="1" />
  <step bean="loadCustomer" />
  <when test="${mode} = REAL">
    <step bean="reserveStock" />
    <step bean="saveOrder" />
  </when>
  <audit event="ORDER_PLACED" />
</request>
```

Steps share a **context**, a map that carries the input and each step's results. The engine owns the transaction, error replies, timing and audit.

Known patterns inside it: *chain of responsibility* (the steps), *template method* (before / do / after in each step), *front controller* (one entry point).

</details>

<details><summary>What it gives you</summary>

- Every API gets audit, logging and error format without extra work.
- You can read a business process in one place and reuse steps.
- A trial run is the same list without the saving steps.

</details>

<details><summary>What to watch for</summary>

- **The context is an untyped map.** Rename a key and nothing fails until run time. No tool can tell you who sets `customer_id`.
- **Order is a hidden dependency.** Step 7 needs a value from step 3, and only the author knows.
- **Configuration becomes a programming language**, without a debugger, types or refactoring tools.
- **One transaction around everything** is convenient until a step calls another service. Then a database connection, and perhaps row locks, are held for as long as the network takes.
- **"Ignore this error" as a setting** is easy to add and hides real failures later.

</details>

<details><summary>If you build one today</summary>

Keep the idea, write it in code with types:

```java
Order placed = pipeline
    .validate(PlaceOrder::check)
    .then(this::reserveStock)     // Function<ValidOrder, ReservedOrder>
    .inTransaction(this::save);
```

Give each step a typed input and output, let each API choose its transaction borders, and keep remote calls outside them.

</details>

<details><summary>Test yourself</summary>

**Q:** What does a shared context map cost compared with typed parameters?
**A:** Missing or renamed keys fail only at run time, and nobody can see which step needs which value.

**Q:** Why is one transaction around the whole pipeline risky?
**A:** Any remote call inside it holds a connection, and maybe locks, while it waits for the network.

</details>

**Learned from:** Prabhav Sachin Sunil (requests as lists of small steps); Deepankar Sarkar (shared context and trial runs).
