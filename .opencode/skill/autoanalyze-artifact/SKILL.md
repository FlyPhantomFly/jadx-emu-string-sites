---
name: autoanalyze-artifact
description: Detect and clear the string-sites autoAnalyze=true artifact that silently runs a 40-minute site analysis during every headless jadx decompile. Use when a jadx run is unexpectedly slow, the startup line shows string-sites autoAnalyze=true, or analyzer aborts pollute a run that should not analyze.
---

# autoAnalyze artifact (string-sites) — notes

`scripts/run-on.sh <apk>` writes `autoAnalyze=true` into
`~/.config/jadx/plugins-data/jadx-emu/data/string-sites/string-sites.properties`, restores the
previous file on exit — but if **no** previous file existed, the restore *deletes* it. What it
cannot undo: an `autoAnalyze=true` file that was left by an earlier session, or a restore that
raced. Consequence observed: every later headless jadx run (any APK) silently runs the full
site analysis during decompile — measured 2,072 sites / **2,458,207 ms (~41 min)** on OnePay
`base.apk` (Addendum 3 of the run report) — polluting unrelated runs with analyzer aborts
(`maxMillis=5000` VMs) and wall-clock time.

Detection: the run log prints `string-sites v… | autoAnalyze=…` at startup — anything but
`false` on a run that should not analyze is the artifact. Fix: write `autoAnalyze=false`
(or delete the properties file) and rerun.

Verified: with `autoAnalyze=false` the analyzer pass is gone from the run and the unpacker's
own abort-free chain is measurable.
