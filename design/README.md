# Design and architecture

How larger systems are put together, and what each choice costs. The patterns are well known and described in general terms. Each page also lists **what to watch for**: the usual risks of the pattern, not a report on any particular system. Examples are invented.

| | Page | The question it answers |
|---|---|---|
| D1 | [Request pipelines](d01-request-pipelines.md) | How can hundreds of APIs share one structure? |
| D2 | [Stored workflows](d02-stored-workflows.md) | What if the server dies in the middle of a long process? |
| D3 | [State machines](d03-state-machines.md) | How do I model a lifecycle that keeps growing? |
| D4 | [Moving money](d04-ledgers.md) | How are balances kept right? |
| D5 | [A second person approves](d05-maker-checker.md) | How do I add "a second person must approve"? |
| D6 | [Many customers, one system](d06-multi-tenancy.md) | How do several customers share one system safely? |
| D7 | [Reading messages safely](d07-message-consumers.md) | What happens to a message that keeps failing? |
| D8 | [Scheduled jobs](d08-scheduled-work.md) | How do I run big jobs across services? |
| D9 | [Keep partners outside](d09-ports-and-plugins.md) | Where do partner and product differences go? |
| D10 | [Replacing an old system](d10-gradual-replacement.md) | How do I modernise without a rewrite? |
| D11 | [Making decisions](d11-decisions.md) | How do I think and talk like a designer? |

**Order:** D3, D1, D2, D4, then any. For system design interviews, D2, D4 and D7 give the most.

**To practise,** pick a page, close it, and draw the boxes and arrows from memory. Then mark every arrow: what if this fails, happens twice, or takes 30 seconds?
