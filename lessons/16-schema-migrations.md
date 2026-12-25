# 16. Changing a live database

**Problem.** You rename a column. For a few minutes, old and new servers run together, and the old ones fail.

**Fix.** Add the new column. Write to both. Copy the old rows. Read the new one. Drop the old one in a later release.

> **Remember:** Old and new code must both work during a release.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>Background</summary>

Tools such as Flyway and Liquibase run numbered scripts once per database and remember a checksum of each.

</details>

<details><summary>The problem in detail</summary>

- Two branches both add `V21`. After the merge, one fails or never runs.
- A script works on an empty database and fails on one where somebody added the column by hand.
- A script that already ran is **edited**. Its checksum no longer matches and the service will not start.
- A column name is a reserved word and only one environment's version complains.
- The script ran, but the new code expects a value that nobody seeded in one tenant.

</details>

<details><summary>The fix in detail</summary>

- **Never edit a script that has run in a shared environment.** Add a new one. If it cannot be avoided, plan the checksum repair for each environment.
- Avoid number clashes: use timestamps, or reserve numbers in one shared place.
- Guard when environments have drifted: `CREATE TABLE IF NOT EXISTS`, or check `information_schema` before `ALTER`. This hides drift too: "the table exists" does not mean it has the right columns.
- **Expand, then contract**, so that old and new code can run together during a deploy:
  1. Add the new column as nullable.
  2. Deploy code that writes both and reads the new one.
  3. Fill in old rows.
  4. Drop the old column in a later release.
- MySQL commits each DDL statement at once. A script that fails in the middle stays half applied, so keep one change per script.
- On large tables, check whether the `ALTER` locks. Test with production-like size.

</details>

<details><summary>Settings are part of the release</summary>

New configuration keys need a default that keeps the old behaviour. A new feature ships **off**, or with empty values that do nothing.

</details>

<details><summary>How to spot it in a code review</summary>

- A changed line in an old migration file.
- `NOT NULL` without a default on a table that has data.
- `DROP` or `RENAME` in the same release as the code that stops using it.

</details>

<details><summary>Test yourself</summary>

**Q:** Why is editing an applied migration harmful even if the SQL is better?
**A:** Databases that already ran it do not run it again, and the checksum check fails at startup. Environments then differ.

**Q:** Why add a column as nullable first?
**A:** Old code still running during the deploy inserts rows without it. NOT NULL would break those inserts.

</details>

**Learned from:** Ashutosh Kumar.
