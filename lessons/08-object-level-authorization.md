# 8. "Logged in" is not "allowed to see this one"

**Learned from:** Ashutosh Kumar.

## What goes wrong

Three common versions of one mistake, known as IDOR or broken object-level authorization:

- A list endpoint takes `companyId` from the request. Leave it out and the filter `(:companyId IS NULL OR company_id = :companyId)` returns **every** company's rows.
- A report is saved with an owner code sent by the browser. It is blank for some users, so all blank-owner users see each other's reports.
- A download endpoint returns a file to anyone who has its id, and the ids are guessable.

In each case the caller is logged in, and nobody asks whether the object is theirs.

## What works

- Work out **who the caller is on the server**, from the session. Never read owner, company or role from the body.
- Turn that into a scope (one company, or all for staff) and add it to the query.
- **Missing scope means nothing**, not everything.
- Use the same rule for list and download, ideally the same query, so a file can be downloaded exactly when it is listed.
- For someone else's object return the same `404` as for one that does not exist. A `403` confirms that the id is real.
- Hiding a menu item is not security. The API must refuse too.
- Do not reuse a configuration list as a permission. "Companies we import data for" does not answer "may this user see company 5?"

## Limits

- Check that the identity header cannot be set by the client. The gateway must overwrite it.
- Old rows without an owner need a decision. Matching nobody is the safe default.
- Scope rules spread easily to things they were not meant for. Tie a rule to the product it was requested for, and test that its neighbours did not change.

## Spot it in review

- `:param IS NULL OR column = :param` on an ownership column.
- `findById(id)` followed directly by a return.
- An owner or role field in a request body.
- Tests that use one user only. Add a second user who must be refused.

## Recall

**Q:** Why is an optional ownership filter dangerous?
**A:** Leaving it out turns the restriction off, so the least informative request returns the most data.

**Q:** Why 404 rather than 403 for another user's file?
**A:** 403 confirms the id exists, which helps someone guessing ids.

**Q:** What is the minimum test for object-level access?
**A:** User B requests user A's object by id and is refused, in both the list and the detail endpoint.
