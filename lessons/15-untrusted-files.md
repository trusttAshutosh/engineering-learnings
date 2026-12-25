# 15. Files from users

**Learned from:** Ashutosh Kumar.

## What goes wrong

- A huge file is read into memory and the service dies.
- The first column is "not found" although it is clearly there. Excel put an invisible **BOM** (`EF BB BF`) in front of it.
- A date loses its time or turns into `45234.5`. Excel stores dates as numbers.
- A file with the wrong columns is accepted, and an hour later every row fails.
- Injected quotes, commas inside values, or an old `.xls` renamed to `.xlsx`.

## What works

**Check in the cheapest order and stop early:**

1. Size, counted **while reading**. `Content-Length` can be missing or false.
2. Real type, from the first bytes. An `.xlsx` is a ZIP and starts with `PK`. Do not trust the extension.
3. Header row: names and order. Refuse at upload with a message naming the wrong column.
4. Row limit.
5. Each row on its own. One bad row should not fail the file; return a result per row.

```java
if (total + n > maxBytes) throw new IllegalArgumentException("File too large");
```

- Stream rows (SAX, fastexcel) rather than loading a whole workbook.
- Remove the BOM, and detect UTF-16.
- Use a CSV library when values may contain commas or quotes. `split(",")` is only for formats you fully control.
- An Excel file is compressed: 1 MB can expand to hundreds. A byte limit on the upload does not limit that; the row limit and streaming do.

**Then process outside the request:** store, acknowledge, work in the background at a safe rate ([lesson 6](06-pace-dont-reject.md)), and offer the result file. If the file **replaces** existing data, check all of it before deleting anything ([lesson 30](30-replacing-data.md)).

## Writing files

Close writers with `try-with-resources`. An unclosed buffered writer loses its last lines. A value starting with `=`, `+`, `-` or `@` can run as a formula when a colleague opens the CSV.

## Recall

**Q:** Why count bytes while reading rather than trusting Content-Length?
**A:** It can be absent or wrong. Counting enforces the limit whatever the client claims.

**Q:** A CSV's first header does not match although it looks identical. First suspect?
**A:** A byte order mark at the start of the file.
