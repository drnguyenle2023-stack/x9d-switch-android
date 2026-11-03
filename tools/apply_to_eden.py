#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-or-later
"""Conservative Eden Android integration. Dry-run by default."""
import argparse
import difflib
from pathlib import Path
import shutil

REL = Path("src/android/app/src/main/java/org/yuzu/yuzu_emu")
SRC = Path(__file__).resolve().parents[1] / "src/org/yuzu/yuzu_emu/x9d"

def replace_once(text: str, old: str, new: str) -> str:
    if text.count(old) != 1:
        raise RuntimeError(f"Expected exactly one match for {old[:65]!r}, found {text.count(old)}")
    return text.replace(old, new, 1)

def integrate(activity: str) -> str:
    if "X9dSessionAdvisor" in activity:
        raise RuntimeError("EmulationActivity already contains X9dSessionAdvisor; manual inspection required.")
    activity = replace_once(
        activity,
        "import org.yuzu.yuzu_emu.model.EmulationViewModel\n",
        "import org.yuzu.yuzu_emu.x9d.X9dSessionAdvisor\n"
        "import org.yuzu.yuzu_emu.model.EmulationViewModel\n",
    )
    new_property = '''    private val x9dAdvisor by lazy {
        X9dSessionAdvisor(
            this,
            fpsProvider = {
                if (NativeLibrary.isRunning() && !NativeLibrary.isPaused()) {
                    NativeLibrary.getPerfStats().getOrNull(1)
                } else null
            },
            shaderCompilerActive = {
                NativeLibrary.isRunning() && NativeLibrary.getShadersBuilding() > 0
            },
            onRecommendation = { decision ->
                if (decision.changed) {
                    Toast.makeText(this, decision.message, Toast.LENGTH_LONG).show()
                }
            }
        )
    }
'''
    activity = replace_once(
        activity,
        "    private val mainHandler = Handler(Looper.getMainLooper())\n",
        "    private val mainHandler = Handler(Looper.getMainLooper())\n" + new_property,
    )
    activity = replace_once(
        activity,
        "    override fun onResume() {\n        super.onResume()\n",
        "    override fun onResume() {\n        super.onResume()\n        x9dAdvisor.start()\n",
    )
    activity = replace_once(
        activity,
        "        stopMotionSensorListener()\n        super.onPause()\n",
        "        stopMotionSensorListener()\n        x9dAdvisor.stop()\n        super.onPause()\n",
    )
    return activity

def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("eden_root", type=Path)
    parser.add_argument("--apply", action="store_true")
    args = parser.parse_args()
    root = args.eden_root.resolve()
    main_path = root / REL
    activity_path = main_path / "activities/EmulationActivity.kt"
    if not activity_path.exists():
        parser.error(f"Not found: {activity_path}")
    old = activity_path.read_text(encoding="utf-8")
    new = integrate(old)
    print("".join(difflib.unified_diff(
        old.splitlines(keepends=True), new.splitlines(keepends=True),
        fromfile="EmulationActivity.kt (Eden)", tofile="EmulationActivity.kt (X9D)"
    )))
    presenter_path = main_path / "features/settings/ui/SettingsFragmentPresenter.kt"
    presenter_old = presenter_path.read_text(encoding="utf-8")
    presenter_new = replace_once(
        presenter_old,
        "    private fun addGraphicsSettings(sl: ArrayList<SettingsItem>) {\n        sl.apply {\n",
        "    private fun addGraphicsSettings(sl: ArrayList<SettingsItem>) {\n        sl.apply {\n" +
        '''            add(
                RunnableSetting(
                    titleString = "X9D: giảm tải đồ họa",
                    descriptionString = "0,75× / 0,5× Handheld; có khôi phục. Dừng game trước khi áp dụng.",
                    isRunnable = !NativeLibrary.isRunning()
                ) {
                    activity?.let { host ->
                        org.yuzu.yuzu_emu.x9d.X9dPerformancePresets.show(
                            host, settingsViewModel.game?.settingsName
                        ) { settingsViewModel.setShouldReloadSettingsList(true) }
                    }
                }
            )
'''
    )
    print("".join(difflib.unified_diff(
        presenter_old.splitlines(keepends=True), presenter_new.splitlines(keepends=True),
        fromfile="SettingsFragmentPresenter.kt (Eden)", tofile="SettingsFragmentPresenter.kt (X9D)"
    )))
    if not args.apply:
        print("DRY-RUN: no files changed.")
        return
    dst_dir = main_path / "x9d"
    dst_dir.mkdir(parents=True, exist_ok=True)
    for source in SRC.glob("*.kt"):
        dst = dst_dir / source.name
        if dst.exists() and dst.read_bytes() != source.read_bytes():
            raise RuntimeError(f"Refusing to overwrite different file: {dst}")
    backup = activity_path.with_suffix(".kt.x9d.bak")
    if backup.exists():
        raise RuntimeError(f"Backup exists: {backup}")
    shutil.copy2(activity_path, backup)
    for source in SRC.glob("*.kt"):
        shutil.copy2(source, dst_dir / source.name)
    activity_path.write_text(new, encoding="utf-8")
    presenter_path.write_text(presenter_new, encoding="utf-8")
    print(f"Applied patch; backup: {backup}")

if __name__ == "__main__":
    main()
