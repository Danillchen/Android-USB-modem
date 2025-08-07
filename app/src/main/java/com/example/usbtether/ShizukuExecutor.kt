package com.example.usbtether

import rikka.shizuku.Shizuku
import android.content.pm.PackageManager

class ShizukuExecutor: Shell {
    private fun ensurePermission(): Boolean {
        if (!Shizuku.pingBinder()) return false
        return Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    }

    override fun run(vararg cmd: String): Shell.Result {
        return try {
            if (!ensurePermission()) return Shell.Result(1, "", "Shizuku permission not granted")
            val proc = Shizuku.newProcess(arrayOf("/system/bin/sh", "-c", cmd.joinToString(" ")), null, null)
            val code = proc.waitFor()
            val out = proc.inputStream.bufferedReader().readText()
            val err = proc.errorStream.bufferedReader().readText()
            Shell.Result(code, out.trim(), err.trim())
        } catch (e: Exception) {
            Shell.Result(1, "", e.message ?: "error")
        }
    }
}