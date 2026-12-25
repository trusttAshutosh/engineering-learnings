# 36. Database scripts on a clean database

**Learned from:** Rohit Raman (scripts that also work on an empty database); Lakshmi Prasanna (removing indexes that another index already covers).

**Builds on:** [lesson 16](16-schema-migrations.md)

## It worked on my database

A script adds a permission below a menu entry:

```sql
INSERT INTO permission (code, menu_id)
VALUES ('REPORT_VIEW', (SELECT id FROM menu WHERE code = 'REPORTS'));
```

On the developer's database, somebody had once added `REPORTS` by hand. On the next one it is missing. The inner select gives `NULL`, the column does not allow it, the script fails, and **the service does not start**.

**What works**

- Create the parent in the same script, if it is missing.
- Join to the parent instead of using an inner select:

```sql
INSERT INTO permission (code, menu_id)
SELECT 'REPORT_VIEW', m.id FROM menu m
WHERE m.code = 'REPORTS' AND NOT EXISTS (SELECT 1 FROM permission WHERE code = 'REPORT_VIEW');
```

This can run twice without harm. But a missing parent now inserts **nothing and says nothing**, so check the result at the end of the script or in a test.

- **Run all scripts from zero on an empty database** in the build. This one test finds nearly every problem of this kind.
- Do not edit a script that has run in production. Its checksum no longer matches, and the tool will stop. Write a new one.

## Indexes you can remove

Every index makes each insert slower and takes memory. An index on `(a)` is usually unnecessary when there is one on `(a, b)`: an index is sorted by its first column, so the longer one can answer the same questions. This is the **leftmost prefix** rule. It does not work for `b` alone.

Before you drop one:

1. Check that the other index exists in **every** environment. They often differ.
2. Is the short one `UNIQUE`? Then it is a rule and not only a speed-up. Keep it.
3. In MySQL 8, make it `INVISIBLE` for a while. If something becomes slow, switch it back on at once.
4. Look at the query plan of the most important queries before and after.

And before you **add** one: a yes/no column such as `is_deleted` rarely helps on its own.

## Recall

**Q:** Why can a script work for the developer and stop another environment from starting?
**A:** It relied on a row somebody had added by hand. Elsewhere the inner select returns NULL and the insert fails.

**Q:** Which test finds most migration problems?
**A:** Running every script from zero on an empty database, in the build.

**Q:** There is an index on (a, b). Which single-column index is usually unnecessary, and when must it stay?
**A:** The one on (a). It must stay if it is UNIQUE, because then it enforces a rule.
