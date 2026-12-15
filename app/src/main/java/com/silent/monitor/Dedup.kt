package com.silent.monitor

/**
 * Evita que a mesma mensagem chegue duas vezes ao seu Telegram quando dois
 * canais a capturam ao mesmo tempo (notificação + tela). Chaves são
 * "pacote|texto normalizado". Memória limitada: só as últimas 800.
 */
object Dedup {
    private const val MAX = 800
    private val seen = object : LinkedHashMap<String, Boolean>(256, 0.75f, true) {
        override fun removeEldestEntry(eldest: Map.Entry<String, Boolean>) = size > MAX
    }

    /** Retorna true se esta chave ainda não foi vista (e a registra). */
    @Synchronized
    fun isNew(key: String): Boolean {
        val normalized = key.trim().lowercase()
        if (normalized.length < 4) return true // textos curtos: manda sempre, sem dedup
        if (seen.containsKey(normalized)) return false
        seen[normalized] = true
        return true
    }
}
