package com.silent.monitor

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

/** Religa os serviços depois que o celular reinicia. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            (Build.VERSION.SDK_INT >= 24 && action == Intent.ACTION_LOCKED_BOOT_COMPLETED)) {
            val i = Intent(context, KeepAliveService::class.java)
            context.startForegroundService(i)
        }
    }
}
