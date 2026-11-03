# X9D reversible GPU-load presets — 2026-11-03

This experiment changes settings, not the emulator CPU/GPU implementation. No measured speedup is claimed.

## Behavior
Graphics settings > X9D: giảm tải đồ họa offers explicit 0.75x or 0.5x resolution presets. Both use Handheld, no anti-aliasing, disk shader cache enabled, frame generation disabled for baseline FPS comparison. It changes only these five settings. It never applies while a game runs. A scope-specific backup persists across app restarts; Restore returns the five original effective values and their global/per-game inheritance flags. Repeated preset selection keeps the original backup.

Global settings apply to games inheriting them; per-game settings affect only that game's config. Further manual edits of the five managed settings after applying a preset will be overwritten by Restore. Dismiss the dialog with Back to make no changes.

## Reproducibility
Upstream pinned to fa03b58f04e994c8967f59a20df6a3e40f25f1b4, the same revision used in verified baseline APK run 41619605963. Baseline main branch remains unchanged.
The upstream already contains LosslessScalingHelper and Vulkan frame-generation controls. Earlier claims that this Eden build lacks all LSFG integration were inaccurate. DLL/GPU support and device behavior are still unverified. No DLL, keys, firmware or games are included.

## Validation so far
Python syntax and patch dry-run/apply on exact upstream revision passed. Dry-run leaves source untouched; second application fails without further mutations. Full Kotlin/Android compilation passed in run 41638721622 for cb2b4d02b6d1623176d974668c39fa9f567c1b44. Android dialog behavior, restore across app restarts and per-game inheritance require device testing.

## Comparison on Honor X9d
Use the same game version, driver, save and scene, with similar battery/temperature.
1. Baseline: original settings, frame generation disabled; warm shader cache then play the scene for 10 minutes.
2. Record original FPS, frame-time behavior, battery temperature and crashes.
3. Stop game; apply 0.75x and repeat. Repeat at 0.5x if image quality is acceptable.
4. Restore and recheck original configuration.
This is a render-quality tradeoff. CPU-bound games may see no FPS gain. Lower pixel counts are not a proportional FPS guarantee.

## Artifact verification — 2026-11-03
- Build 41638721622 succeeded; artifact 13234517219 created at 13:30 UTC (20:30 Vietnam).
- Downloaded artifact ZIP independently; digest matches e84cedf793f391048db049ceee782abf9c1afae2ae87f80497264fcc1f4a6cd0.
- APK: app-mainline-relWithDebInfo.apk, 51,751,570 bytes; SHA-256 44476fa51e19fc75d365b88d34cb82d9bc50a176bf761ca4b4b11ebd4d49f30b.
- Independent checks passed ZIP integrity, manifest/DEX presence, all seven ELF libraries AArch64 and expected libyuzu-android.so, and no common key/game file names.
- CI apksigner v2 verification passed; signer SHA-256 9d09b2001be0dde93ea0444c536b72270fab3eb1a2fccfd56e1a3c46cc0d7af1 matches the verified baseline. Signature validation was not repeated locally.
- Actual install, preset/restore UI behavior, FPS, thermal and stability tests on Honor X9d remain pending. No measured improvement claimed.
