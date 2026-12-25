# H. Micrometer: put the old value back

**Problem.** A task sets the current user on a thread and clears it afterwards. The thread already had a user, who is now gone.

**Fix.** Save the old value, set yours, run, then put the old one back.

> **Remember:** Changed something for a moment? Put the old value back.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The idea</summary>

Take a snapshot of the `ThreadLocal` values on one thread, set them on another, and put things back afterwards:

```java
try (Scope scope = snapshot.setThreadLocals()) {
    task.run();
}
```

</details>

<details><summary>What to notice</summary>

- **It restores, it does not just clear.** Before setting a value it saves the previous one, and `close()` puts that back. Lesson 19 says "clear in finally", which is right for a fresh pool thread. If the task runs on a thread that **already has a context**, as with caller-runs, clearing would wipe the caller's values. Restoring is correct in both cases.
- **It undoes in reverse order**, as with nested resources.
- **Missing values matter.** If the snapshot has no user but the thread still has an old one, the option `clearMissing` decides whether the old one is removed. Without it, a stale value can stay.
- **`try`-with-resources** makes the undo impossible to forget, also when the task throws.

</details>

<details><summary>The general skill</summary>

Whenever code changes something shared for a while (a setting, the current user, a time zone, a test fixture), use the same form: **save, set, run, restore**, tied to a scope.

</details>

<details><summary>Test yourself</summary>

**Q:** Why is restoring the old context better than clearing it?
**A:** The task may run on a thread that already had a context, for example with caller-runs. Clearing would lose it for the rest of that request.

**Q:** Which coding form guarantees that the undo step runs?
**A:** An object with close() used in try-with-resources, or finally.

</details>

<details><summary>Who wrote it, and where to read the code</summary>

**Main authors of this class:** [Rossen Stoyanchev](https://github.com/rstoyanchev), Dariusz Jędrzejczyk · **Builds on:** [lesson 19](../lessons/19-cache-and-context.md)

**Read:** [DefaultContextSnapshot](https://github.com/micrometer-metrics/context-propagation/blob/27df7b830e9916829ae0ff0b555f0e7254464f43/context-propagation/src/main/java/io/micrometer/context/DefaultContextSnapshot.java) (about 150 lines)

</details>
