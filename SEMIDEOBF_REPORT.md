# via-release semi-deobfuscation report (final pass)

Input: Client.patched2.jar (auth bypass + Un logger strip already applied)
Output: Client.semideobf.jar
- size: 44,954,407 bytes
- sha256: 4c678f6d912a7e7f84a4c7779bbf720f5e8927f1479d04feee8d4e3e5d486a4a

## Coverage

- 3,648 classes total, all entries preserved.
- 1,695 classes carried Skidfuscator encrypted strings.
- 1,344 / 1,695 (79.3%) of those were modified.
- 1,167 / 1,695 (68.8%) had their encrypted `<clinit>` fully replaced:
  - 993 pure clinit classes rewritten to plaintext field assignments.
  - 174 mixed clinit classes had the decrypt prologue sliced out, plaintext
    static-field assignments prepended, and the original normal init suffix kept.
- 1,311 classes had constant string uses inlined into methods:
  - 250 static final String GETSTATIC -> LDC.
  - 2,555 direct constant String[] loads.
  - 1,209 local-alias constant String[] loads.
- Remaining: 528 classes still contain the original decryptor:
  - 177 were at least partly cleaned by string inlining.
  - 351 are untouched (listed in untouched_classes.txt).
  - 528 list in remaining_clinit_encrypted.txt.

## Value recovery

- 1,598 / 1,695 classes (94.3%) successfully initialized in the isolated probe
  (with LWJGL native DLLs extracted from libs.jar).
- 97 still fail in a headless probe due to missing Minecraft singleton state,
  OpenGL context, or Bootstrap ordering.

## Validation

- TestAuth: X=true j=1337 K()=true.
- TestUn: all logger methods silent.
- -Xverify:all: all 3,648 classes load with 0 errors.
- Re-dumped clinit values on Client.semideobf.jar: no regressions; all static
  field values match the original dump except net.US.t (a currentTimeMillis
  field, expected to differ between runs).
- Slicing was restricted with a 259-class VerifyError blacklist; those classes
  keep their original clinit but still get constant inlining where possible.

## Remaining work if pushed further

- The 351 untouched classes mostly depend on full Minecraft client/GL state
  during static init; handling them needs stubbing or a static interpreter.
- The 177 inlined-only classes need local-variable-aware prologue slicing
  (their suffix reads locals created by the decrypt prologue).
- No control-flow unflattening or original-name restoration was done.
