# F. Spring: caching a request body, and what the class does not promise

**Main authors:** [Juergen Hoeller](https://github.com/jhoeller), [Brian Clozel](https://github.com/bclozel) · **Builds on:** [lesson 14](../lessons/14-request-bodies.md)
**Read:** [ContentCachingRequestWrapper](https://github.com/spring-projects/spring-framework/blob/e10abffd4398bfd17280ced2a992d348c8f0de8a/spring-web/src/main/java/org/springframework/web/util/ContentCachingRequestWrapper.java)

## The idea

The class **copies bytes while someone else reads them**. It does not read anything itself, and it does **not** make the body readable twice. Many people assume that it does.

| | Caches on read | Buffers first (the lesson 14 lab) |
|---|---|---|
| Good for | Logging after the request | Checking a body, then passing it on |
| If nobody reads the body | Cache is empty | Body is there |
| Can the next reader read again? | No | Yes |

So read the cached content **after** `chain.doFilter(...)`. Before it, the cache is empty.

## What to notice

- **It works with bytes.** Text is only produced on request, with a named charset.
- **A size limit must be given.** Beyond it the application still gets the whole body, and only the copy stops.
- **The limit has a hook.** A subclass can override `handleContentOverflow` to refuse large bodies. Most users need no change; those who do have a clear place.
- **Form posts are special.** Asking for a parameter makes the server consume the body, so the class rebuilds it from the parameters.
- **The comments say what does not happen.** Copy that habit: write down the assumption a reader is likely to get wrong.

## Recall

**Q:** You log getContentAsByteArray() before calling the filter chain. What do you see?
**A:** Nothing. The class only copies what others read, and no one has read the body yet.

**Q:** Can a second filter read the body again through this wrapper?
**A:** No. It returns the same, already consumed stream. You need a wrapper that buffers first and gives out new streams.
