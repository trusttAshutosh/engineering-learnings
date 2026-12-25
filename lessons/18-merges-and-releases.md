# 18. A merge can lose code

**Problem.** Two branches merge without a conflict. A week later an old bug is back, because the fix is gone.

**Fix.** After each merge, build and run the tests. Give every fix its own test.

> **Remember:** Git compares lines. It does not understand code.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem in detail</summary>

A merge between long-lived branches reports no conflict and still breaks things:

- One branch deletes a method and the other adds a new caller. **Git sees no conflict**; the build fails.
- Resolving a conflict with "take theirs" on a whole file removes a feature that existed only on your side.
- Both sides added the same method in different places. Now there are two.
- Worst: everything compiles and a fix has quietly disappeared. The bug returns weeks later.

Git merges *lines*. It does not know what the code means.

</details>

<details><summary>The fix in detail</summary>

- After each merge **compile and run the tests** before pushing.
- Compare with both parents and read what vanished:

```bash
git show --cc <merge>                      # lines that differ from both parents
git diff <merge>^1 <merge> -- path/File    # what our side lost or gained
git log -S"methodName" --oneline --all     # which commit removed it
```

- Every fix has a test. A lost fix then fails the build.
- Keep branches short and merge often. The pain grows with the distance.
- Copying commits with `cherry-pick` gives one change several hashes. Branches then disagree about what they contain. Track by ticket or subject, or use `git cherry` / `git log --cherry-pick`.

</details>

<details><summary>Small, reversible releases</summary>

- Separate deploy from release: ship new behaviour behind a switch that is **off**, then turn it on.
- Prefer reverting to repairing in a hurry. Know that merging a branch again after its merge was reverted does **not** bring the changes back; you must revert the revert.
- Do not mix a refactor with a fix. If the fix has to be undone, the refactor goes too.

</details>

<details><summary>How to spot it in a code review</summary>

- A merge commit with edits nobody mentioned.
- "Resolved conflicts" with no test run.
- A pull request for one ticket that touches unrelated features.

</details>

<details><summary>Test yourself</summary>

**Q:** How can a merge without conflicts break the build?
**A:** The two sides changed different lines that depend on each other, such as a deleted method and a new call to it.

**Q:** Which command finds the commit that removed a method?
**A:** git log -S"methodName", which lists commits that changed how often the text occurs.

</details>

**Learned from:** Ashutosh Kumar.
