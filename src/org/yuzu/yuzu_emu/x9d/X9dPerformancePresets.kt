// SPDX-License-Identifier: GPL-3.0-or-later
package org.yuzu.yuzu_emu.x9d

import android.content.Context
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import org.json.JSONObject
import org.yuzu.yuzu_emu.NativeLibrary
import org.yuzu.yuzu_emu.features.settings.model.IntSetting
import org.yuzu.yuzu_emu.features.settings.model.BooleanSetting
import org.yuzu.yuzu_emu.utils.NativeConfig

/** Explicit, reversible settings presets; never run while emulation is active. */
object X9dPerformancePresets {
    private val ints = listOf(IntSetting.RENDERER_RESOLUTION, IntSetting.RENDERER_ANTI_ALIASING)
    private val bools = listOf(BooleanSetting.USE_DOCKED_MODE,
        BooleanSetting.RENDERER_USE_DISK_SHADER_CACHE, BooleanSetting.RENDERER_FRAME_GEN)

    fun show(activity: FragmentActivity, gameScope: String?, refreshed: () -> Unit) {
        val perGame = NativeConfig.isPerGameConfigLoaded()
        if (NativeLibrary.isRunning() || perGame != (gameScope != null)) return
        val scope = if (perGame) "game:$gameScope" else "global"
        val prefs = activity.getSharedPreferences("x9d_performance_backup_v1", Context.MODE_PRIVATE)
        fun valid() = !NativeLibrary.isRunning() &&
            NativeConfig.isPerGameConfigLoaded() == perGame && !activity.isFinishing
        fun save() {
            if (perGame) NativeConfig.savePerGameConfig() else NativeConfig.saveGlobalConfig()
            refreshed()
        }
        fun applyPreset(resolution: Int) {
            if (!valid()) return
            if (!prefs.contains(scope)) {
                val backup = JSONObject()
                ints.forEach { s ->
                    backup.put(s.key, JSONObject().put("value", s.getInt(needsGlobal = false))
                        .put("global", s.global))
                }
                bools.forEach { s ->
                    backup.put(s.key, JSONObject().put("value", s.getBoolean(needsGlobal = false))
                        .put("global", s.global))
                }
                if (!prefs.edit().putString(scope, backup.toString()).commit()) {
                    Toast.makeText(activity, "Không lưu được bản khôi phục; chưa đổi cấu hình.",
                        Toast.LENGTH_LONG).show()
                    return
                }
            }
            ints.forEach { it.global = !perGame }
            bools.forEach { it.global = !perGame }
            IntSetting.RENDERER_RESOLUTION.setInt(resolution)
            IntSetting.RENDERER_ANTI_ALIASING.setInt(0)
            BooleanSetting.USE_DOCKED_MODE.setBoolean(false)
            BooleanSetting.RENDERER_USE_DISK_SHADER_CACHE.setBoolean(true)
            BooleanSetting.RENDERER_FRAME_GEN.setBoolean(false)
            save()
            Toast.makeText(activity, "Đã áp dụng. Hãy so sánh cùng cảnh chơi trước và sau.",
                Toast.LENGTH_LONG).show()
        }
        val target = if (perGame) "game này" else "cấu hình chung"
        val dialog = MaterialAlertDialogBuilder(activity)
            .setTitle("X9D: giảm tải đồ họa")
            .setMessage("Áp dụng cho $target: Handheld, tắt khử răng cưa, bật cache shader, " +
                "tắt tạo khung hình để đo FPS gốc. 0,75× giữ hình rõ hơn; 0,5× giảm tải mạnh hơn. " +
                "Hình có thể mờ hơn. Không bảo đảm tăng FPS nếu game nghẽn CPU.")
            .setPositiveButton("0,75×") { _, _ -> applyPreset(2) }
            .setNegativeButton("0,5×") { _, _ -> applyPreset(1) }
            .setNeutralButton("Khôi phục") { _, _ ->
                if (valid()) {
                    val raw = prefs.getString(scope, null)
                    if (raw != null) {
                        val backup = JSONObject(raw)
                        ints.forEach { s ->
                            val entry = backup.getJSONObject(s.key)
                            s.global = !perGame
                            s.setInt(entry.getInt("value"))
                            s.global = entry.getBoolean("global")
                        }
                        bools.forEach { s ->
                            val entry = backup.getJSONObject(s.key)
                            s.global = !perGame
                            s.setBoolean(entry.getBoolean("value"))
                            s.global = entry.getBoolean("global")
                        }
                        save()
                        prefs.edit().remove(scope).apply()
                        Toast.makeText(activity, "Đã khôi phục các thiết lập trước khi áp dụng X9D.",
                            Toast.LENGTH_LONG).show()
                    }
                }
            }.create()
        dialog.setOnShowListener {
            dialog.getButton(android.content.DialogInterface.BUTTON_NEUTRAL).isEnabled =
                prefs.contains(scope)
        }
        dialog.show()
    }
}
