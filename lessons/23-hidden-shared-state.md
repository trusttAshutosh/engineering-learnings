# 23. One object, many users

**Problem.** One shared object keeps "the current user" in a field. Two requests arrive together, and one gets the other's data.

**Fix.** Pass user data as parameters. Keep only settings in shared objects.

> **Remember:** If everybody shares it, nothing personal belongs in it.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem in detail</summary>

Once in ten thousand requests, a user sees another user's reference number. Nobody can reproduce it.

A service object exists **once** and serves all requests. Someone stored request data in one of its fields:

```java
@Service class QuoteClient {
    private String authHeader;                       // one field for everybody
    Quote get(User u) { authHeader = u.header(); return call(authHeader); }
}
```

Two requests at the same moment, and one is sent with the other's header.

</details>

<details><summary>Where it hides</summary>

- Fields in singleton services: headers, URLs, "current" anything, lists that are filled in steps.
- **Formatters that are not thread-safe**, such as a `static SimpleDateFormat` or `DecimalFormat`. They return wrong dates without an error. Use `DateTimeFormatter`.
- **Cookies in a shared HTTP client.** Many clients store cookies by default, so one caller's session cookie travels with the next caller's request. Turn the store off in shared clients.
- **"Now" stored in a field.** `private final Instant expiry = Instant.now().plus(30, MINUTES)` in a shared object is calculated once, at start-up. Half an hour later, everything it creates has already expired. It passes every quick test. Calculate it inside the method.
- Encryption helpers that keep "the key" in a field.
- A `HashMap` used as a cache by many threads.
- **A shared request context.** A helper sets `mode = "BY_CODE"` for its own call and does not put the old value back. The next step reads it and does something else. Here even one thread is enough. Save, set, call, **restore in `finally`**.

</details>

<details><summary>The fix in detail</summary>

Pass request data as **parameters**. Objects used by all should hold only settings and other such objects, in `final` fields.

To publish a new version of a shared map, build it completely and then swap one `volatile` reference.

</details>

<details><summary>Why it appears "suddenly"</summary>

The bug may be years old. A limit of 200 threads kept overlaps rare. More traffic, or virtual threads, removes that protection. Look for shared state **before** you raise concurrency.

</details>

<details><summary>How to test it</summary>

Start several calls, hold them all at a barrier in the middle, let them go together, and check that each one sees only its own values.

</details>

<details><summary>How to spot it in a code review</summary>

- A field in a singleton that is not `final`.
- `static` with a formatter, list, map or builder.
- A setter called on a shared service just before its method.

</details>

<details><summary>Test yourself</summary>

**Q:** Why is "now plus 30 minutes" in a field of a shared object a bug that quick tests miss?
**A:** It is calculated once at start-up, so it is right for the first 30 minutes and wrong for ever after.

**Q:** Why can moving to virtual threads reveal old bugs?
**A:** The old thread limit kept overlaps rare. With many more parallel requests, shared fields are overwritten often.

**Q:** What can go wrong with a shared HTTP client's default settings?
**A:** It may keep cookies, so that one user's session is sent with another user's request.

**Q:** A helper must change a value in a shared context for one call. What is the safe form?
**A:** Save the old value, set, call, and restore it in finally.

</details>

**Related:** [lesson 19](19-cache-and-context.md)

**Learned from:** Deepankar Sarkar (moving request data out of shared objects); Abhishek Puranik (restoring a shared context after a call); Anuradha Dhanakodi (a date formatter that threads can share); Vivek Ravichandran (calculating an expiry time on each call).
