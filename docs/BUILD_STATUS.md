# X9D build development — 2026-11-03

## Evidence before this change
- Repository visibility verified private through GitHub metadata.
- Run 41618233317 failed during CMake configuration: required glslangValidator was missing.
- Existing commit 5ca64daa3654d6550c5868b91e475f78021aa878 installs glslang-tools.
- Run 41618863370 was still building native ARM64 code when this change was prepared. No APK verified yet.

## Changes
- Fix a resume crash: X9dSessionAdvisor restarts elapsed time after pause, so the policy must reset its observation clock and partial sample counters. Keep its conservative recommended profile across resume.
- Add two policy regression cases for resumed clocks and stale counters (12 cases total).
- Run policy tests before compiling upstream.
- Validate APK ZIP integrity, manifest/DEX presence, AArch64 ELF native libraries including libyuzu-android.so, absence of common key/game file types, signature and manifest metadata.
- Record SHA-256, size and ABI in diagnostic artifacts.
- Serialize future builds without cancelling running jobs; include tests in push triggers.

## Limits and pending checks
- Run 41619605963 for b8aa23673f66505d08554e841f3058f00f5b1f1b passed all 12 policy tests and upstream integration; native ARM64 compilation remains in progress.
- Local checks passed: workflow YAML, bash syntax for nine run steps, Python compilation, and five synthetic APK validation cases. These are not verification of a real APK.
- Artifact download and independent verification remain pending until the new run succeeds.
- No device install, game boot, FPS, thermals, memory, suspend/resume or stability measurements on Honor X9d yet.
- X9D currently recommends settings; it does not apply render scale or Vulkan worker changes. No performance gain claimed.
- Upstream is still fetched at its moving default branch. The workflow records the actual upstream SHA; pin a tested revision after obtaining a verified build.
- Filename screening is not a full content audit. No firmware, keys or game data were added by these changes.

## Verified build result — 2026-11-03
- Run 41619605963 for b8aa23673f66505d08554e841f3058f00f5b1f1b completed successfully. APK artifact 13225713775 uploaded at 11:23 UTC (18:23 Vietnam).
- Downloaded artifact independently; ZIP checksum matched GitHub digest 684223c29879c5c253eaf47d1006ecdcd5a695c04d5ce73890f76909f3548aba.
- APK app-mainline-relWithDebInfo.apk: 51,740,806 bytes; SHA-256 a027c46e4b3dfa460d10a0fbb4dbcb727028abb5146a30a1d2fe022b746e923c.
- Independent ZIP CRC, manifest/DEX presence and all seven native ELF libraries passed; only arm64-v8a, including libyuzu-android.so.
- CI apksigner verification passed APK Signature Scheme v2; aapt confirmed arm64-v8a. Signature verification was performed in CI, not repeated locally.
- Prior pending build/artifact notes above are superseded by this result. Device installation, game compatibility, performance and thermal testing remain unverified.
