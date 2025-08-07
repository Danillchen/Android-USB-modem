package com.example.usbtether

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import kotlinx.coroutines.*

class UsbTetherTileService: TileService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val shell: Shell = ShizukuExecutor()

    override fun onStartListening() {
        super.onStartListening()
        updateState()
    }

    override fun onClick() {
        super.onClick()
        qsTile?.state = Tile.STATE_UNAVAILABLE
        qsTile?.updateTile()
        scope.launch { toggle() }
    }

    private fun updateState() {
        scope.launch {
            val enabled = isUsbTetherEnabled()
            withContext(Dispatchers.Main) {
                qsTile?.state = if (enabled) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
                qsTile?.updateTile()
            }
        }
    }

    private suspend fun toggle() {
        val enabled = isUsbTetherEnabled()
        val ok = if (enabled) disableUsbTether() else enableUsbTether()
        withContext(Dispatchers.Main) { updateState() }
        if (!ok) showToast("Нужен Shizuku и активное USB-подключение")
    }

    private fun showToast(msg: String) = scope.launch(Dispatchers.Main) {
        Toast.makeText(this@UsbTetherTileService, msg, Toast.LENGTH_SHORT).show()
    }

    private fun isUsbTetherEnabled(): Boolean {
        val r1 = shell.run("cmd", "tethering", "usb", "get")
        if (r1.ok && r1.out.isNotEmpty()) {
            return r1.out.contains("true", ignoreCase = true)
        }
        val r2 = shell.run("/system/bin/sh", "-c", "ip link show | grep -E 'rndis|usb' | grep -q UP")
        return r2.code == 0
    }

    private fun enableUsbTether(): Boolean {
        var r = shell.run("cmd", "tethering", "usb", "set", "true")
        if (r.ok) return true
        r = shell.run("cmd", "tethering", "start", "usb")
        if (r.ok) return true
        r = shell.run("svc", "usb", "setFunctions", "rndis")
        return r.ok
    }

    private fun disableUsbTether(): Boolean {
        var r = shell.run("cmd", "tethering", "usb", "set", "false")
        if (r.ok) return true
        r = shell.run("cmd", "tethering", "stop", "usb")
        if (r.ok) return true
        r = shell.run("svc", "usb", "setFunctions", "none")
        return r.ok
    }
}