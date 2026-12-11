# Changes

## 0.3.2

- A sink is linked to the helper call that feeds it more often: branch targets were read twice, once correctly and once as if relative, and the extra offset could split a straight-line block. Only the real targets count now.
- A config value that does not parse is logged at WARN with its key and value, and the default is used. Before, it was ignored silently.
- A long analysis logs how many methods it has scanned every 30 seconds.
- A helper call site can no longer drop out of the report: if a helper had no code to run, the site is reported as `ANALYSIS_FAILED` instead of being skipped without a trace. Helpers are only chosen when their code is in the dex, so this does not happen today.
- The logged version matches the build (it said 0.3.0 in 0.3.1), and the required engine is 0.4.4, the oldest release this is built and tested against.
- The smoke script uses a private temp directory instead of fixed `/tmp` paths and no longer checks one assertion twice. The deploy script no longer names an old engine default.
- The engine pin moved from 0.2.0 to 0.4.4 on 2026-11-30 (31 tests and SMOKE passed on the tagged engine).

## 0.3.1

- Helper calls under an **incomplete** dataflow are now reported as `ANALYSIS_INCOMPLETE` ("dataflow stopped early; reachability unknown") instead of asserting `UNREACHABLE` — mirroring the sink handling in the same scan, so a capped run no longer claims dead code.
- The `confidenceOf` documentation was corrected to the actual rule (a synthetic name AND a decoder-shaped body; canonical in 0.3.0) — three contradictory comments collapsed into one.
- A no-op assertion was removed from the tests.
- Real-target evidence: OnePay 5.102.5 `base.apk` — 1148 sites (7 decrypted, 44 trivial, 631 folded, 466 skipped), 12 decryptor helpers identified.

## 0.3.0

Recovered strings are now sorted into decrypted, trivial and folded by how they were recovered, instead of a single "decoded" count that mixed real decryptor output with library constants.

A helper counts as a decryptor when its name looks obfuscated and it either does arithmetic on its input or calls another obfuscated helper. Helpers with ordinary names, and short-named ones that only call framework methods, are folded. That keeps things like WorkManager's `"WM-"` tag prefixer and Microblink's `"mb."` key builder out of the decrypted list. Both only build a string from constants.

The decision doesn't depend on being able to see inside the inner decryptor, so the same string gets the same label whichever dex files are loaded.

Tried on two real DexGuard apps (OnePay and VFS Global).

## 0.2.0

Now built against `io.github.flyphantomfly:jadx-emu` 0.2.0 and released under GPLv2.

## 0.1.0

First version: dataflow pass, helpers found by usage, and the skipped-site report.
