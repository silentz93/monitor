package com.silent.monitor

import android.content.Context
import org.json.JSONObject
import java.io.DataOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Envia texto, áudios de voz e documentos para o seu Telegram via Bot API.
 * Nenhuma outra dependência externa: só HTTPS padrão do Android.
 */
object TelegramSender {

    fun prefs(ctx: Context) = ctx.getSharedPreferences("cfg", Context.MODE_PRIVATE)

    private fun token(ctx: Context): String =
        prefs(ctx).getString("token", "") ?: ""

    private fun chatId(ctx: Context): String =
        prefs(ctx).getString("chatId", "") ?: ""

    fun configured(ctx: Context): Boolean =
        token(ctx).isNotBlank() && chatId(ctx).isNotBlank()

    /** Envia texto (dividido em pedaços de até 3500 caracteres). Assíncrono. */
    fun sendText(ctx: Context, text: String) {
        if (text.isBlank()) return
        Thread {
            try {
                var remaining = text.trim()
                while (remaining.isNotEmpty()) {
                    val chunk = if (remaining.length > 3500) remaining.substring(0, 3500) else remaining
                    remaining = if (remaining.length > 3500) remaining.substring(3500) else ""
                    post(ctx, "sendMessage",
                        JSONObject()
                            .put("chat_id", chatId(ctx))
                            .put("text", chunk)
                            .put("disable_web_page_preview", true))
                }
            } catch (_: Exception) { /* sem rede agora: descarta, não trava */ }
        }.start()
    }

    /**
     * Envia um arquivo de áudio como mensagem de voz. Síncrono: retorna true
     * SOMENTE quando o Telegram confirmar ("ok":true) — a fila local só apaga
     * a cópia depois do envio real.
     */
    fun sendAudioFile(ctx: Context, file: File): Boolean {
        return try { uploadMultipart(ctx, file, "voice", "audio.opus", "audio/ogg") } catch (_: Exception) { false }
    }

    /** Envia um arquivo de áudio como DOCUMENTO (ex.: gravações de chamada). */
    fun sendDocumentFile(ctx: Context, file: File): Boolean {
        return try { uploadMultipart(ctx, file, "document", file.name.ifBlank { "ligacao.m4a" }, "application/octet-stream") } catch (_: Exception) { false }
    }

    private fun post(ctx: Context, method: String, body: JSONObject): String {
        val conn = (URL("https://api.telegram.org/bot${token(ctx)}/$method")
            .openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 15_000
            readTimeout = 30_000
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
        }
        conn.outputStream.use { it.write(body.toString().toByteArray()) }
        val resp = try { conn.inputStream.bufferedReader().readText() } catch (_: Exception) { "" }
        conn.disconnect()
        return resp
    }

    /** Upload multipart genérico (voice ou document). Retorna true só com "ok":true. */
    private fun uploadMultipart(ctx: Context, file: File, field: String, filename: String, contentType: String): Boolean {
        if (!file.exists() || file.length() == 0L) return false
        val boundary = "----MonitorBoundary9f8e7d6c5b4a"
        val method = if (field == "voice") "sendVoice" else "sendDocument"
        val conn = (URL("https://api.telegram.org/bot${token(ctx)}/$method")
            .openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 20_000
            readTimeout = 120_000
            setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
        }
        val out = DataOutputStream(conn.outputStream)
        out.writeBytes("--$boundary\r\n"
            + "Content-Disposition: form-data; name=\"chat_id\"\r\n\r\n${chatId(ctx)}\r\n")
        out.writeBytes("--$boundary\r\n"
            + "Content-Disposition: form-data; name=\"$field\"; filename=\"$filename\"\r\n"
            + "Content-Type: $contentType\r\n\r\n")
        out.write(file.readBytes())
        out.writeBytes("\r\n--$boundary--\r\n")
        out.flush()
        out.close()
        val ok = try {
            conn.inputStream.bufferedReader().readText().contains("\"ok\":true")
        } catch (_: Exception) { false }
        conn.disconnect()
        return ok
    }
}
