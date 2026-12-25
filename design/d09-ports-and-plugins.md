# D9. Keep partners outside

**Problem.** The code is full of "if partner A ... else if partner B".

**Fix.** Describe what you need in one interface. Write one class for each partner.

> **Remember:** Your core should not know any partner's name.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem</summary>

Your system works with several banks, couriers or products. Each has its own format, rules and faults. Without a border, they spread everywhere.

</details>

<details><summary>Three sizes of the same idea</summary>

**1. A port for something you do not control.** The core defines a narrow interface in its own words, and one class knows the details:

```java
interface DocumentStore { StoredDocument save(OrderId order, Document doc); }
```

It pays off most when the answer **is not known yet**. If nobody has decided how files will be sent, write the port, finish and test everything else, and add the real class later.

**2. A strategy chosen at run time.** Several implementations of one interface, selected by a code: `paymentService` + `BankA`. Look them up **at start-up**, so that a missing one stops the release and not a customer.

**3. A plugin for a whole product.** The core knows tasks, statuses and assignment. The plugin brings its own table, steps, file format and settings. The test: can you delete the plugin's folder and still compile the core?

</details>

<details><summary>What to watch for</summary>

- **Core that knows the plugin.** The common tables carry a column for one product, or the "general" status table lists the states of the first one. That is normal with one plugin. **The second one shows what is really common**, so plan time to correct the border then, and do not guess it earlier.
- **An interface that copies the partner's API** protects nothing. When they rename a field, your interface changes.
- **Say what failure means.** Does the port throw or return a result? "The upload failed, retry later; never undo the closed order" belongs in its comment.
- **One implementation for ever.** An interface with one class and no test double is only an extra file.

</details>

<details><summary>Test yourself</summary>

**Q:** When is an interface most useful even with only one implementation?
**A:** When the outside part is undecided or out of your control. The rest can be built and tested without it.

**Q:** How can you test whether a plugin is really separate?
**A:** Remove its folder. The core should still compile.

</details>

**Related:** [lesson 17](../lessons/17-integrating-with-partners.md)

**Learned from:** Deepankar Sarkar (choosing a partner at run time); Abhishek Puranik (storage behind an interface); Ashutosh Kumar (plugins for product differences).
