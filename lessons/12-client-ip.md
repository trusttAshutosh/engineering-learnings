# 12. Which IP address is the customer's?

**Problem.** You want the customer's IP address. You get the address of your own proxy, or one the customer made up.

**Fix.** Read the X-Forwarded-For header from the right. Take the first address that is not your own proxy.

> **Remember:** Users can fake the IP address they send.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The problem in detail</summary>

A rule says "block when customer and agent are on the same network". It looks like one comparison and takes many attempts to get right:

- Behind a load balancer, the socket address is the **load balancer**. All users look the same.
- `X-Forwarded-For` holds a chain: `client, proxy1, proxy2`. Each proxy appends the address it saw. **The client can send its own header**, so the left end can be forged.
- `customerIps.contains(agentIp)` on strings: `"10.0.0.11".contains("10.0.0.1")` is true, and **`anything.contains("")` is true**, so a missing address blocks everyone.
- Each entry route (web, bulk upload, message queue) resolves the address differently, so the same user passes on one and is blocked on another.

</details>

<details><summary>The fix in detail</summary>

- Know your proxies. Walk the chain **from the right**, skip the ones you run, and take the first address that is not yours.
- Let the edge gateway overwrite the header, so inner services receive a trusted value.
- Resolve in **one shared function** used by every route. For queued work, store the address in the message at entry; there is no request later.
- Parse into addresses and compare exact values as sets, never substrings.
- Decide what "unknown" does, on purpose.
- Log which source was used (header, socket, stored). Without that, production cases cannot be explained.

</details>

<details><summary>When this is not enough</summary>

An IP address is a weak identity. One office or mobile network shares one public address among many people, and one person changes address often. Use it as a signal. If it must block, provide a switch and expect false alarms.

</details>

<details><summary>How to spot it in a code review</summary>

- `split(",")[0]` on `X-Forwarded-For` in a security decision.
- `contains` between two strings that hold lists.
- A security check with no defined behaviour for blank input.

</details>

<details><summary>Test yourself</summary>

**Q:** Why read X-Forwarded-For from the right?
**A:** Your own proxies wrote the right end. Everything further left may have come from the client.

**Q:** What does "abc".contains("") return, and why does it matter?
**A:** True. A missing value silently counts as a match.

</details>

**Run it:** `java labs/ClientIp.java`

**Learned from:** Ashutosh Kumar.
