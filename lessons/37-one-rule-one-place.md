# 37. One rule, one place

**Problem.** Twelve screens contain the same 20 lines. You fix a bug in one. Eleven still have it.

**Fix.** Move the rule into one function with a clear name.

> **Remember:** If all copies must change together, keep only one.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem in detail</summary>

Twelve list screens each contain the same 20 lines that read the page size and use 10 if it is missing. Someone fixes a bug in one of them. Eleven still have it. A year later nobody knows which of the twelve versions is meant to be right.

</details>

<details><summary>The fix in detail</summary>

**Move the rule into one function with a name.** Not to save lines, but so that there is *one* place to read, test and change.

```java
Page page = Page.from(request);   // defaults, limits and bad input are handled here
```

**Give decisions their own small class** with no database and no HTTP:

```java
final class NewAttemptPolicy {
    /** A new attempt only when every earlier one has clearly failed. */
    static boolean allowed(List<Attempt> earlier) {
        return earlier.stream().allMatch(a -> a.status().isFailed());
    }
}
```

- It can be tested with ten short tests, without starting anything.
- The question "may the customer try again?" has one answer, for the API and for the nightly job.
- An empty list gives `true`: the first attempt is allowed. Check that `allMatch` on "nothing" says what you mean.
- It decides **before** the partner is called. Refusing early is easier than cleaning up two running attempts.

A check like this can still be passed by two requests at once. The database must have the last word ([lesson 1](01-check-then-act.md)).

</details>

<details><summary>When not to share</summary>

Two pieces of code that look alike today may change for different reasons tomorrow. A helper with four boolean parameters is a sign that they were not the same thing.

Ask: **if this rule changes, must it change everywhere?** If yes, share it. If no, leave the copy.

</details>

<details><summary>Doing it safely</summary>

1. Compare the copies line by line. The small differences are bugs, or they are intended. Find out which.
2. Write tests for today's behaviour.
3. Move one caller at a time.
4. Do not change behaviour in the same commit.

</details>

<details><summary>Test yourself</summary>

**Q:** What is the real reason to remove duplicated code?
**A:** The rule then has one place to read, test and fix. Saving lines is a side effect.

**Q:** Which question tells you whether two similar pieces should be shared?
**A:** If this rule changes, must it change in both places?

**Q:** What do you gain from a decision class without database access?
**A:** Quick, complete tests, and the same answer wherever the question is asked.

</details>

**Learned from:** Chandu T (moving repeated paging and query code into shared helpers); Rohit Raman (one small class that decides whether a new attempt is allowed).
