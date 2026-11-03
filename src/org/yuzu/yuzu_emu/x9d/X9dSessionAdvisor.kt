// SPDX-License-Identifier: GPL-3.0-or-later
package org.yuzu.yuzu_emu.x9d

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.util.Log

/**
 * Observes low-memory, Android thermal status and Eden FPS.
 * Makes recommendations only. It cannot change live graphics settings.
 */
class X9dSessionAdvisor(
    context: Context,
    private val fpsProvider: (() -> Double?)? = null,
    private val shaderCompilerActive: (() -> Boolean)? = null,
    private val targetFps: Int = 30,
    private val onRecommendation: (X9dDecision) -> Unit = {}
) {
    private val appContext = context.applicationContext
    private val handler = Handler(Looper.getMainLooper())
    private val policy = X9dPolicyEngine()
    private val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as PowerManager
    private val activityManager = appContext.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    private var startedAtMs = 0L
    private var running = false

    private val poll = object : Runnable {
        override fun run() {
            if (!running) return
            val thermal = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                powerManager.currentThermalStatus.coerceIn(0, 6)
            } else 0
            val memory = ActivityManager.MemoryInfo()
            activityManager.getMemoryInfo(memory)
            val fps = runCatching { fpsProvider?.invoke() }.getOrNull()
                ?.takeIf { it.isFinite() && it >= 0 }
            val compiling = runCatching { shaderCompilerActive?.invoke() }.getOrNull() ?: false
            val decision = policy.observe(
                X9dSample(
                    elapsedMs = SystemClock.elapsedRealtime() - startedAtMs,
                    thermalStatus = thermal,
                    systemLowMemory = memory.lowMemory,
                    fps = fps,
                    targetFps = targetFps,
                    shadersCompiling = compiling
                )
            )
            if (decision.changed || thermal >= 3) {
                Log.w("X9dAdvisor", "profile=${decision.recommended}, cause=${decision.reason}: ${decision.message}")
                onRecommendation(decision)
            }
            handler.postDelayed(this, 10_000L)
        }
    }
    fun start() {
        if (running) return
        running = true
        policy.beginObservationWindow()
        startedAtMs = SystemClock.elapsedRealtime()
        handler.post(poll)
    }
    fun stop() {
        running = false
        handler.removeCallbacks(poll)
    }
}
