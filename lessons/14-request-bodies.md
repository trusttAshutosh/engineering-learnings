# 14. A request body can be read once

**Problem.** A filter reads the upload to log it. The next step finds it empty.

**Fix.** Keep the bytes and give each reader its own copy.

> **Remember:** After one read, the body is empty.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem in detail</summary>

A gateway checks and logs JSON requests, then forwards them. File upload is added and breaks in several ways:

- A filter reads the body. The next reader finds it **empty**.
- The body is read as *text*. Bytes that are not valid UTF-8 are replaced, so every image or Excel file arrives **corrupted**. Text files survive, so the first test passes.
- Someone calls `getParameter()`. The server parses the multipart body to find form fields, which **consumes** it.
- To get uploads working, authentication and permission checks are skipped for `multipart/*`. Now **a header the client chooses switches security off**.

</details>

<details><summary>The fix in detail</summary>

- Wrap the request once, keep the raw **bytes**, and give each reader a fresh stream over them.
- Never convert a body to a `String` unless its type is text and you know the charset.
- For uploads, authenticate with headers and leave the body alone. Run the *same* permission check as for JSON.
- Forward the original `Content-Type` unchanged. It holds the multipart boundary.
- Limit the size. Buffering means that each upload costs its full size in memory; for large files, stream.

</details>

<details><summary>Every path must answer</summary>

A filter that returns early without writing a response or calling the next filter leaves the client with a blank 200 or a hang. Check every branch.

</details>

<details><summary>How to spot it in a code review</summary>

- `getReader()` or `new String(bytes)` in generic proxy code.
- `if (contentType.startsWith("multipart/")) skip...` in a security filter.
- An upload test that uses only a text file. Use random bytes and compare checksums.

</details>

<details><summary>Test yourself</summary>

**Q:** Why does a text file survive a bytes-to-String-to-bytes round trip when an image does not?
**A:** Its bytes are valid UTF-8. An image contains sequences that are not, and decoding replaces them for good.

**Q:** Why is skipping a check by content type a security hole?
**A:** The client chooses the content type, so the client decides whether it is checked.

</details>

**Run it:** `java labs/BodyOnce.java`

**Learned from:** Ashutosh Kumar.
