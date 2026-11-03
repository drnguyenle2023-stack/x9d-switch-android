// SPDX-License-Identifier: GPL-3.0-or-later
package org.yuzu.yuzu_emu.x9d

/** The policy suggests a profile only. It never changes the running renderer. */
enum class X9dProfile(val renderScale: Double, val vulkanWorkersHint: Int) {
    STABLE(0.50, 4),
    BALANCED(0.75, 4),
    QUALITY(1.00, 4)
}

enum class X9dReason {
    NONE, THERMAL_WARNING, SERIOUS_THERMAL, LOW_MEMORY, LOW_FPS,
    SHADER_COMPILATION, RECOVERED
}

data class X9dSample(
    val elapsedMs: Long,
    val thermalStatus: Int,
    val systemLowMemory: Boolean,
    val fps: Double? = null,
    val targetFps: Int = 30,
    val shadersCompiling: Boolean = false
)

data class X9dDecision(
    val recommended: X9dProfile,
    val reason: X9dReason,
    val changed: Boolean,
    val thermalWarning: Boolean,
    val message: String
)

class X9dPolicyEngine(initial: X9dProfile = X9dProfile.BALANCED) {
    var recommended: X9dProfile = initial
        private set
    private var lastElapsedMs: Long = -1L
    private var moderateSamples = 0
    private var lowMemorySamples = 0
    private var lowFpsSamples = 0

    /** Start a fresh active observation window, retaining the conservative recommendation. */
    fun beginObservationWindow() {
        lastElapsedMs = -1L
        moderateSamples = 0
        lowMemorySamples = 0
        lowFpsSamples = 0
    }

    fun observe(sample: X9dSample): X9dDecision {
        require(sample.elapsedMs >= 0) { "elapsedMs must be >= 0" }
        require(sample.targetFps in 15..120) { "targetFps must be in 15..120" }
        require(sample.thermalStatus in 0..6) { "thermalStatus must be in 0..6" }
        require(sample.fps == null || (sample.fps.isFinite() && sample.fps >= 0)) {
            "fps must be null or a finite nonnegative value"
        }
        require(sample.elapsedMs >= lastElapsedMs) { "elapsedMs cannot go backwards" }
        lastElapsedMs = sample.elapsedMs

        val heat = sample.thermalStatus
        moderateSamples = if (heat >= 2) moderateSamples + 1 else 0
        lowMemorySamples = if (sample.systemLowMemory) lowMemorySamples + 1 else 0
        val eligibleFps = sample.elapsedMs >= 60_000L && !sample.shadersCompiling
        val lowFps = sample.fps != null && sample.fps < sample.targetFps * 0.75
        lowFpsSamples = if (eligibleFps && lowFps) lowFpsSamples + 1 else 0
        val cause = when {
            heat >= 3 -> X9dReason.SERIOUS_THERMAL
            moderateSamples >= 2 -> X9dReason.THERMAL_WARNING
            lowMemorySamples >= 2 -> X9dReason.LOW_MEMORY
            lowFpsSamples >= 3 -> X9dReason.LOW_FPS
            sample.shadersCompiling -> X9dReason.SHADER_COMPILATION
            else -> X9dReason.NONE
        }
        val before = recommended
        if (cause in setOf(
            X9dReason.SERIOUS_THERMAL, X9dReason.THERMAL_WARNING,
            X9dReason.LOW_MEMORY, X9dReason.LOW_FPS
        )) {
            recommended = X9dProfile.STABLE
        }
        val message = when (cause) {
            X9dReason.SERIOUS_THERMAL -> "Nhiệt độ cao: lưu game, tạm nghỉ; ưu tiên Stable sau khi khởi động lại."
            X9dReason.THERMAL_WARNING -> "Thiết bị nóng liên tục: đề xuất Stable cho lượt chơi sau."
            X9dReason.LOW_MEMORY -> "Android báo thiếu RAM: giảm tải ở lần khởi động game tiếp theo."
            X9dReason.LOW_FPS -> "FPS thấp liên tục: thử hạ độ phân giải khi khởi động lại game."
            X9dReason.SHADER_COMPILATION -> "Đang biên dịch shader: chưa dùng FPS để đánh giá hiệu năng."
            else -> "Chưa có tín hiệu cần giảm tải."
        }
        return X9dDecision(recommended, cause, before != recommended, heat >= 2, message)
    }
}
