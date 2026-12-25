# D. AWS SDK: retries with a limit

**Problem.** A service is down. Every client tries three times, so it gets three times the traffic.

**Fix.** Each client has a limited number of retries to spend. Successes add more. At zero, it stops retrying.

> **Remember:** Retries help with small problems and worsen big ones.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The idea</summary>

"Three attempts" sounds harmless. When a service is down, it means **three times the traffic** just when it can least handle it.

So each retry must also **pay** from a shared bucket. It starts at 500 tokens and a retry costs a few. A success after a retry gives back what that retry took; a first-time success gives back one. During an outage the bucket empties and retries stop. When calls succeed again, it fills up.

A retry happens only if all three answers are yes:

1. Is this error retryable?
2. Are attempts left? (3 in total by default, including the first)
3. Can we pay for it?

</details>

<details><summary>What to notice</summary>

- **A few single failures** still get retries. **A general failure** does not. A fixed attempt count cannot tell these apart.
- **Full jitter.** The wait is a random time between 0 and the exponential limit (base, 2 x base, 4 x base..., with a maximum). Clients that failed together do not come back together.
- **"You are too fast" is treated differently** from "I am broken": a longer base wait (1 second) for throttling.
- **The server may suggest a delay**, and the code takes it into account.

</details>

<details><summary>Try it</summary>

Find a retry in your own code. Which of the three questions does it ask?

</details>

<details><summary>Test yourself</summary>

**Q:** Why is "max 3 attempts" not enough protection during an outage?
**A:** Every caller uses all its attempts, so the failing service gets up to three times its normal traffic.

**Q:** What is full jitter and why use it?
**A:** Wait a random time between zero and the exponential limit. It spreads out clients that failed at the same moment.

</details>

<details><summary>Who wrote it, and where to read the code</summary>

**Main author of these classes:** [Manuel Sugawara](https://github.com/sugmanue) · **Builds on:** [lesson 5](../lessons/05-timeouts-retries-locks.md)

**Read:** `refreshTokenOrThrow` in [BaseRetryStrategy](https://github.com/aws/aws-sdk-java-v2/blob/cf439f4102b6610c37958db67f2352b6faa18356/core/retries/src/main/java/software/amazon/awssdk/retries/internal/BaseRetryStrategy.java), then [TokenBucket](https://github.com/aws/aws-sdk-java-v2/blob/cf439f4102b6610c37958db67f2352b6faa18356/core/retries/src/main/java/software/amazon/awssdk/retries/internal/circuitbreaker/TokenBucket.java)

</details>

**Run it:** `java labs/RetryStorm.java`
