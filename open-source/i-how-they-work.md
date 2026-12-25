# I. How strong contributors work

Code is half of it. These habits come from real changes and discussions, and you can copy them this week.

## 1. Explain the change in three parts

Netty commits use **Motivation, Modification, Result**. [Norman Maurer's CI cache fix](https://github.com/netty/netty/commit/57107c7757) explains why a cache was never found (its key was calculated before the build in one place and after it in another), what changed, and what is better now. Someone without any context can follow it.

If you cannot write the Motivation, you do not understand the change yet. That is a good test for code you did not type yourself.

## 2. Say what you did not check

In [another Netty fix](https://github.com/netty/netty/commit/17108051a8) the author writes that there is no regression test and why, and that the change was only compiled. Reviewers then know where to look. It builds more trust than "tested".

## 3. Bring numbers

[Ben Manes](https://github.com/ben-manes/caffeine/commit/c979029d85) (Caffeine) gives the benchmark, the Java version, before and after, **and the case where nothing changed**. "Faster" without a number is an opinion.

## 4. Make the bug happen every time

In a [question about a race in Caffeine](https://github.com/ben-manes/caffeine/issues/1690), he first changed the user's test so that it **failed consistently**, then listed the events in order. It turned out to be expected behaviour. He then asked what the user really wanted and suggested something simpler: a `volatile` immutable map that a scheduled task replaces.

A flaky failure is not understood. Work on the reproduction before the fix.

## 5. Give each field one writer

A [Kafka fix](https://github.com/apache/kafka/pull/21279) removes a race without a lock. Two paths wrote the same retry time, and the slower one could overwrite the newer value. Now only the response handler writes it. Before adding a lock, ask whether one of the writers can go. It is the idea behind [lesson 3](../lessons/03-terminal-states.md).

## 6. Put a limit where the cost is

In [Spring](https://github.com/spring-projects/spring-framework/commit/e12f0761f3), Rossen Stoyanchev moved a memory limit from the class that reads data to the class that **holds** it. The old place was convenient and measured the wrong thing.

## Read a project in 30 minutes

1. Read the README, above all its limits and warnings.
2. Pick **one** question, such as "what happens when the pool is empty?".
3. Find the public method and follow only that path.
4. Read its tests: they list the cases the author worries about.
5. Run `git log -p -- <file>` or open the file's history. Each odd-looking line usually has a bug behind it.
6. Write three sentences: the idea, one surprise, one thing to use.

## A first contribution

Start with a failing test for an open issue, a clearer error message, or a documentation gap that confused you. Read `CONTRIBUTING` first, and keep the change small. Check your employer's policy on open source work.

## Recall

**Q:** What are the three parts of a Netty commit message?
**A:** Motivation (the problem), Modification (what changed) and Result (what is better now).

**Q:** What should you do before fixing a flaky race?
**A:** Make it fail every time, for example with barriers, and write down the order of events.

**Q:** How can a race be removed without a lock?
**A:** Give the field a single writer, so that there is nothing to coordinate.
