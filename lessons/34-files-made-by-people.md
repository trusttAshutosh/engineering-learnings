# 34. People change their files

**Problem.** Someone adds a column to the monthly sheet. Everything moves one place, and surnames become cities.

**Fix.** Check the column names before you read any data.

> **Remember:** A file that is almost right loads wrong data.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem in detail</summary>

Someone adds a column to the monthly sheet. Everything moves one place to the right. The upload succeeds, and 4,000 people now have a city as their surname.

Files typed by people change without warning. The danger is not the file that fails; it is the file that **almost** fits.

</details>

<details><summary>What works: check in three steps</summary>

**1. Is it the right kind of file?** Look at the content, not at the name. Excel files start with `PK`, because they are zip files, and renaming one to `.csv` does not change that. Tell the user what to do: "Only .csv files are allowed."

**2. Is it the right layout?** Compare the header row with the expected one **before reading any data**. Better still, find columns by name, so that their order does not matter. An empty file is an error as well.

**3. Is each row right?** Collect the errors with their row numbers and return them together. Keep each failed row and its reason, so that people can correct a few rows without uploading the whole file again.

</details>

<details><summary>Small traps</summary>

- **BOM.** Excel puts an invisible character at the start of a UTF-8 CSV. The first header is then not equal to `"name"`, although it looks the same.
- **A quote that is never closed** swallows the rest of the file as one cell. Report it.
- **Quoted cells** may contain commas, line breaks and doubled quotes. `split(",")` fails on all three.
- **Numbers in Excel:** long ids lose digits, leading zeros vanish and dates become numbers.

</details>

<details><summary>A parser is easier to read as states</summary>

One loop with five flags is hard to follow. Name the states instead: *inside quotes* and *outside quotes*. Give each its own small method that decides what one character means there. The same idea helps with any input that you read piece by piece.

Prefer a tested library where you can add one.

</details>

<details><summary>How to spot it in a code review</summary>

- `row.get(3)` with no header check.
- `fileName.endsWith(".csv")` as the only check.
- Stopping at the first bad row, or skipping bad rows without saying so.

</details>

<details><summary>Test yourself</summary>

**Q:** Which file is more dangerous than one that cannot be read?
**A:** One that almost fits, for example with a moved column. It loads wrong data without an error.

**Q:** What should be checked before the first data row is read?
**A:** The kind of file from its content, and the header row against the expected columns.

**Q:** Why can the first header of a CSV differ from "name" although it looks the same?
**A:** An invisible byte order mark may stand in front of it.

</details>

**Related:** [lesson 15](15-untrusted-files.md), [lesson 30](30-replacing-data.md)

**Learned from:** Ritika Bhadani (checking the content and not the name, and a clear CSV reader); Dineshkumar A B (checking the header row first); Nitesh Kumar (keeping failed rows so that they can be tried again).
