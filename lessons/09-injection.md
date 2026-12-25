# 9. When user text becomes a command

**Problem.** User text is pasted into a database query. An attacker writes a piece of query, and the database runs it.

**Fix.** Send values as parameters. Choose table and column names from your own fixed list.

> **Remember:** Never build commands from user text.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem in detail</summary>

Everyone knows to bind values: `WHERE id = ?`. Two cases remain:

- **Names cannot be bound.** `SELECT COUNT(*) FROM ?` is not valid SQL, so table and column names get concatenated.
- **An API accepts pieces of a query.** Reporting tools let the browser send `where` or `having` text inside JSON. A proxy that forwards it hands your database to the client.

Database errors make it easier for an attacker: a message with the failed SQL shows the schema.

</details>

<details><summary>The fix in detail</summary>

**Names:** choose from a fixed list. If names are generated, check the strict shape and quote them.

```java
Pattern SAFE = Pattern.compile("[A-Za-z_][A-Za-z0-9_]{0,63}");
if (!SAFE.matcher(table).matches()) throw new IllegalArgumentException("bad table name");
String sql = "SELECT COUNT(*) FROM `" + table + "`";
```

**Sort order:** map client values to your own: `Map.of("date", "created_on")`.

**Query fragments:** best is not to accept them. Take structured filters (field, operator, value) and build the SQL yourself. If a third-party tool needs fragments, a proxy can walk the whole JSON tree, check every known fragment key and allow only simple characters.

**Errors:** log the detail on the server, return a general message.

**Beneath all of it:** a read-only database user that sees only the needed tables. When a filter fails, this limits the damage.

</details>

<details><summary>When this is not enough</summary>

A list of forbidden words is the weakest tool. It misses new tricks (encodings, unusual functions, a key nobody listed) and blocks honest input (a column called `from_date`, a customer called "Union"). Treat it as an extra layer, never the fix.

The same thinking covers shell commands, file paths, templates, and log lines, where a newline in user input can fake an entry.

</details>

<details><summary>How to spot it in a code review</summary>

- `+` or string formatting next to `SELECT`, `ORDER BY`, `FROM`, `IN (`.
- Raw exception text in a response.
- A regex full of SQL keywords presented as the solution.

</details>

<details><summary>Test yourself</summary>

**Q:** Why can a table name not be a bound parameter?
**A:** The database plans the statement before values arrive, and the plan depends on the table. Only values can be bound.

**Q:** Allowlist or blocklist, and why?
**A:** Allowlist. You can describe the few valid inputs completely; you cannot list every attack.

</details>

**Learned from:** Ashutosh Kumar.
