// SPDX-License-Identifier: GPL-3.0-or-later
package org.yuzu.yuzu_emu.x9d

private fun sample(t: Long, heat: Int = 0, lowMem: Boolean = false,
                   fps: Double? = null, shader: Boolean = false) =
    X9dSample(t, heat, lowMem, fps, 30, shader)

private fun test(name: String, block: () -> Unit) {
    block()
    println("PASS: $name")
}
fun main() {
    test("default balanced") {
        val engine = X9dPolicyEngine()
        check(engine.observe(sample(0)).recommended == X9dProfile.BALANCED)
    }
    test("serious thermal immediately advises stable") {
        val engine = X9dPolicyEngine(X9dProfile.QUALITY)
        val result = engine.observe(sample(1_000, heat = 3))
        check(result.changed && result.recommended == X9dProfile.STABLE)
        check(result.thermalWarning)
    }
    test("one moderate reading is not enough") {
        val engine = X9dPolicyEngine()
        check(!engine.observe(sample(10_000, heat = 2)).changed)
        check(engine.observe(sample(20_000, heat = 2)).changed)
    }
    test("moderate counter resets on cool sample") {
        val engine = X9dPolicyEngine()
        engine.observe(sample(0, heat = 2))
        engine.observe(sample(10_000, heat = 0))
        check(!engine.observe(sample(20_000, heat = 2)).changed)
    }
    test("two low-memory signals trigger stable") {
        val engine = X9dPolicyEngine()
        check(!engine.observe(sample(0, lowMem = true)).changed)
        check(engine.observe(sample(10_000, lowMem = true)).reason == X9dReason.LOW_MEMORY)
    }
    test("startup and shader compilation ignore low fps") {
        val engine = X9dPolicyEngine()
        for (i in 0..9) {
            val now = i * 10_000L
            val result = engine.observe(sample(now, fps = 8.0, shader = now >= 60_000))
            check(result.recommended == X9dProfile.BALANCED)
        }
    }
    test("three low fps samples after warmup recommend stable") {
        val engine = X9dPolicyEngine()
        engine.observe(sample(60_000, fps = 21.0))
        engine.observe(sample(70_000, fps = 20.0))
        val result = engine.observe(sample(80_000, fps = 20.0))
        check(result.reason == X9dReason.LOW_FPS && result.changed)
    }
    test("recovery does not automatically upshift") {
        val engine = X9dPolicyEngine()
        engine.observe(sample(0, heat = 4))
        check(engine.observe(sample(120_000, heat = 0, fps = 30.0)).recommended == X9dProfile.STABLE)
    }
    test("bad input rejected") {
        val engine = X9dPolicyEngine()
        check(runCatching { engine.observe(sample(-1)) }.isFailure)
        engine.observe(sample(1_000))
        check(runCatching { engine.observe(sample(100)) }.isFailure)
    }
    test("repeated severe signal does not re-trigger changed") {
        val engine = X9dPolicyEngine()
        check(engine.observe(sample(0, heat = 5)).changed)
        check(!engine.observe(sample(10_000, heat = 5)).changed)
    }
    test("resume accepts reset clock and retains stable recommendation") {
        val engine = X9dPolicyEngine()
        engine.observe(sample(90_000, heat = 3))
        engine.beginObservationWindow()
        check(engine.observe(sample(0)).recommended == X9dProfile.STABLE)
        engine.observe(sample(10_000))
    }
    test("resume discards incomplete pre-pause signal counts") {
        val engine = X9dPolicyEngine()
        engine.observe(sample(90_000, heat = 2, lowMem = true, fps = 10.0))
        engine.beginObservationWindow()
        check(!engine.observe(sample(0, heat = 2, lowMem = true, fps = 10.0)).changed)
        check(engine.observe(sample(10_000, heat = 2)).changed)
    }
    println("12/12 policy tests passed")
}
