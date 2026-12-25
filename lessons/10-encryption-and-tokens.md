# 10. Encryption that fails closed, and tokens you cannot leak

**Learned from:** Ashutosh Kumar.

**Lab:** `java labs/SealedField.java`

## What goes wrong

Imagine a helper that encrypts personal data before storing it. The helper has a size limit, and when anything fails it **returns the plain text**. Short values work in every test. A real document is larger, so it is stored readable, with no error anywhere.

Unit tests often miss this, because the helper is usually mocked. To catch it, run the flow end to end and **look at the stored row**.

## What works

**Fail closed.** If encryption fails, throw and store nothing. Never return the input.

**Authenticated encryption**, such as AES-256-GCM. It hides the data and also detects changes.

- A new random 12-byte IV for every encryption. Reusing an IV with the same key breaks GCM.
- Store `v1:` + Base64(IV + ciphertext + tag). The IV is not secret. The version prefix lets you change algorithm or key later, and lets decrypt refuse values it did not write.
- Do not use one key for everything. Derive one per purpose; HKDF is the standard way.

**Tokens in links** (password reset, invitation):

- Generate at least 128 random bits with `SecureRandom`.
- Store the **SHA-256 hash** and look up by hash. A leaked table then contains no usable links.
- A fast hash is fine because the token is long and random. **Passwords are different** and need a slow hash (Argon2, bcrypt).
- Start the expiry when the link is sent, not when the row is created.

**Collect less.** If a list shows a name and an area, store a masked name and the area separately, so that the list never decrypts anything.

## Spot it in review

- `catch (Exception e) { return plainText; }`
- `AES` or `AES/ECB` with no mode or IV.
- A constant IV, or `Random` rather than `SecureRandom`.
- A sensitive column with no test asserting that the stored value does not contain the input.

## Recall

**Q:** What does "fail closed" mean for encryption?
**A:** On any failure nothing is stored or returned as if it were protected. The operation fails visibly.

**Q:** What does GCM give you that CBC alone does not?
**A:** Integrity. A changed ciphertext fails to decrypt rather than giving altered data.

**Q:** Why may a random token use SHA-256 when a password may not?
**A:** 128 random bits cannot be guessed at any speed. Passwords can, so each guess has to be slow.
