# G. Tink: hard to use wrongly

**Problem.** Each encryption needs a new random value. People forget, and then the encryption can be broken.

**Fix.** Tink makes the value itself. The normal method does not let you pass one.

> **Remember:** Make the right way easy and the wrong way hard.

*That is the whole idea. Open a part below only if you want more.*

<details><summary>The idea</summary>

Reusing a nonce (IV) breaks AES-GCM. Tink does not ask you to remember that. The normal `encrypt` has **no nonce parameter**: it creates a random one and puts it in front of the result.

The version that accepts a nonce exists for internal use, and its name begins with **`Insecure`**. Anyone who types that must stop and think, and a reviewer can search for it.

</details>

<details><summary>What to notice</summary>

- **`encrypt(plaintext, associatedData)`.** The second value is not hidden, but it is protected. Pass the record id: a ciphertext copied to another row then fails to decrypt. The lesson 10 lab does not do this yet.
- **A key prefix on the output** tells which key was used, so keys can be replaced without re-encrypting everything at once.
- **Nothing is ignored.** Wrong sizes, a text that is too short and an unexpected number of written bytes all throw.

</details>

<details><summary>The skill beyond encryption</summary>

Make the right way the easy way and give the dangerous way an ugly name.

- `findOrder(id)` is easy to misuse. `findOrder(id, currentUser)` forces the question from [lesson 8](../lessons/08-object-level-authorization.md).
- Rather than `send(true, false)`, use named types.
- Name the exception to the rule: `findOrderWithoutOwnerCheck(id)`.

In real projects, use Tink or a similar library rather than your own cipher code.

</details>

<details><summary>Try it</summary>

Add associated data to `labs/SealedField.java` with `cipher.updateAAD(...)`. Show that a value encrypted for order 7 cannot be decrypted for order 8.

</details>

<details><summary>Test yourself</summary>

**Q:** How does Tink stop developers from reusing a nonce?
**A:** The normal method takes no nonce and generates a random one. The version that accepts one is marked Insecure in its name.

**Q:** What is associated data good for?
**A:** It ties a ciphertext to its context, such as a record id, so that it cannot be moved to another record unnoticed.

</details>

<details><summary>Who wrote it, and where to read the code</summary>

**Main authors of these classes:** [Jürg Wullschleger](https://github.com/juergw), [tholenst](https://github.com/tholenst) · **Builds on:** [lesson 10](../lessons/10-encryption-and-tokens.md)

**Read:** [AesGcmJce](https://github.com/tink-crypto/tink-java/blob/b9a8ac3e46aef202b332a4f68911e0ab56fa48b6/src/main/java/com/google/crypto/tink/subtle/AesGcmJce.java) next to [InsecureNonceAesGcmJce](https://github.com/tink-crypto/tink-java/blob/b9a8ac3e46aef202b332a4f68911e0ab56fa48b6/src/main/java/com/google/crypto/tink/aead/internal/InsecureNonceAesGcmJce.java)

</details>
