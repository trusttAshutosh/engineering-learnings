# C. Resilience4j: a rate limiter without locks

**Main authors of this class:** [Bohdan Storozhuk](https://github.com/storozhukBM), [Robert Winkler](https://github.com/RobWin) · **Builds on:** [lesson 6](../lessons/06-pace-dont-reject.md)
**Read:** [AtomicRateLimiter](https://github.com/resilience4j/resilience4j/blob/2671d78c7b9852f9947199a932b26e050c0c6d65/resilience4j-ratelimiter/src/main/java/io/github/resilience4j/ratelimiter/internal/AtomicRateLimiter.java), mainly `calculateNextState` and `reservePermissions`

## The idea

All state sits in **one immutable object**: current cycle, remaining permits, time to wait. To take a permit:

1. read the current state;
2. calculate the next state in a function with no side effects;
3. swap it with compare-and-set. If someone else was faster, start again.

There is no lock and no background timer. When a request arrives, the code works out how many cycles have passed and adds those permits.

## What to notice

- **Permits can go negative.** That is a booking: "you may go in 1.4 seconds". Waiting callers already have their place.
- **It books only if you can wait long enough.** If the wait is longer than your timeout, no permit is used.
- **But you still wait.** `acquirePermission` then blocks for the whole timeout before it returns `false`. A crowd of callers with a long timeout holds a crowd of threads and is refused anyway. This is why lesson 6 paces work *before* handing it out.
- **The clock is a parameter.** Tests pass a fake one, so they need no sleeping and are never flaky.
- **Splitting the calculation from the swap** makes the hard part an ordinary function that you can test.

## Use it yourself

```java
record State(long cycle, int permits) {}
AtomicReference<State> ref = new AtomicReference<>(new State(0, 20));
State next = ref.updateAndGet(s -> calculate(s, clock.get()));   // may run more than once
```

Because the function can run again, it must not log, call or save anything.

## Recall

**Q:** Why keep the limiter's state in one immutable object rather than two atomic fields?
**A:** One compare-and-set changes everything together. With two fields another thread could see a new cycle with old permits.

**Q:** Why must the function passed to updateAndGet have no side effects?
**A:** It is run again whenever another thread wins the swap, so any side effect could happen several times.
