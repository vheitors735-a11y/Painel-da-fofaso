package com.nyx.injector

import java.io.BufferedReader

object ShizukuManager {

    @Volatile var granted: Boolean = false
        private set

    fun init(onReady: (Boolean) -> Unit) {
        Thread {
            val ok = ping()
            granted = ok
            onReady(ok)
        }.start()
    }

    fun ping(): Boolean = try {
        val p = ProcessBuilder("su", "-c", "id").start()
        val out = p.inputStream.bufferedReader().readText()
        p.waitFor()
        out.contains("uid=0")
    } catch (_: Throwable) { false }

    fun shell(cmd: String): String {
        return try {
            val p = ProcessBuilder("su", "-c", cmd).start()
            val out = p.inputStream.bufferedReader().use(BufferedReader::readText)
            val err = p.errorStream.bufferedReader().use(BufferedReader::readText)
            p.waitFor()
            (out + err).trim()
        } catch (e: Throwable) {
            "root_err: ${e.message}"
        }
    }

    fun shellAsync(cmd: String, cb: (String) -> Unit) {
        Thread { cb(shell(cmd)) }.start()
    }
}
