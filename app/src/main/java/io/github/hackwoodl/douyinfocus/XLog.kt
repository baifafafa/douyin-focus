package io.github.hackwoodl.douyinfocus

import android.util.Log
import de.robv.android.xposed.XposedBridge
import io.github.hackwoodl.douyinfocus.core.model.LogMode
import io.github.hackwoodl.douyinfocus.core.model.ModuleConfig
import java.util.concurrent.atomic.AtomicInteger

/**
 * 轻量日志工具：同时写入 logcat 与 LSPosed 日志，绝不写外存、绝不联网。
 *
 * 日志策略由 ModuleConfig.logMode / logMaxEntries 控制：
 * - OFF：全部静默
 * - NORMAL（默认）：仅输出错误 e()
 * - VERBOSE：输出 i/d/e；logMaxEntries > 0 时最多输出 N 条，超过后静默
 */
object XLog {

    @Volatile
    private var mode: LogMode = LogMode.NORMAL

    @Volatile
    private var maxEntries: Int = 0 // 0 = 不限制；仅 VERBOSE 生效

    private val emitted = AtomicInteger(0)

    fun configure(mode: LogMode, maxEntries: Int) {
        this.mode = mode
        this.maxEntries = maxEntries.coerceAtLeast(0)
        emitted.set(0)
    }

    fun resetCounter() {
        emitted.set(0)
    }

    private fun shouldEmit(level: Char): Boolean {
        return when (mode) {
            LogMode.OFF -> false
            LogMode.NORMAL -> level == 'E'
            LogMode.VERBOSE -> {
                val limit = maxEntries
                if (limit > 0 && emitted.incrementAndGet() > limit) {
                    false
                } else {
                    true
                }
            }
        }
    }

    private fun emit(level: Char, msg: String, t: Throwable? = null) {
        if (!shouldEmit(level)) return

        try {
            when (level) {
                'I' -> Log.i(ModuleConfig.LOG_TAG, msg)
                'D' -> Log.d(ModuleConfig.LOG_TAG, msg)
                'E' -> Log.e(ModuleConfig.LOG_TAG, msg, t)
            }
        } catch (_: Throwable) {}

        try {
            val prefix = "[${ModuleConfig.LOG_TAG}]"
            when (level) {
                'I' -> XposedBridge.log("$prefix $msg")
                'D' -> XposedBridge.log("$prefix $msg")
                'E' -> {
                    XposedBridge.log("$prefix[E] $msg")
                    if (t != null) XposedBridge.log(t)
                }
            }
        } catch (_: Throwable) {}
    }

    fun i(msg: String) = emit('I', msg)
    fun d(msg: String) = emit('D', msg)
    fun e(msg: String, t: Throwable? = null) = emit('E', msg, t)
}