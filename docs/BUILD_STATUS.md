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
- Policy tests and full Android build must pass in GitHub Actions; local Kotlin compiler unavailable when preparing this change.
- Artifact download and independent verification remain pending until the new run succeeds.
- No device install, game boot, FPS, thermals, memory, suspend/resume or stability measurements on Honor X9d yet.
- X9D currently recommends settings; it does not apply render scale or Vulkan worker changes. No performance gain claimed.
- Upstream is still fetched at its moving default branch. The workflow records the actual upstream SHA; pin a tested revision after obtaining a verified build.
- Filename screening is not a full content audit. No firmware, keys or game data were added by these changes.
