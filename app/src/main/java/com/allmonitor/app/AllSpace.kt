package com.allmonitor.app

import android.content.Context
import android.webkit.WebView
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.allmonitor.app.ui.AiPlatform
import com.allmonitor.app.ui.MuseAccount
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import kotlin.coroutines.resume

enum class SpaceStatus { PENDING, DONE, FAILED }

data class SpaceMessage(
    val id: Long,
    /** null berarti pesan dari pengguna. */
    val accountId: String?,
    val author: String,
    val text: String,
    val status: SpaceStatus = SpaceStatus.DONE
)

/** Ruang diskusi: pesan diketik ke halaman tiap AI di HP, lalu balasannya dibaca kembali. Tanpa server. */
class AllSpace(
    private val context: Context,
    private val scope: CoroutineScope,
    private val webViewFor: (MuseAccount) -> WebView
) {
    val messages = mutableStateListOf<SpaceMessage>()
    var running by mutableStateOf(false)
        private set
    var activeIds by mutableStateOf<Set<String>>(emptySet())
        private set
    var excludedIds by mutableStateOf<Set<String>>(emptySet())
        private set

    private var session: Job? = null
    private val turns = mutableMapOf<String, Job>()
    private var nextId = 1L
    private val prefs = context.getSharedPreferences("all_space", Context.MODE_PRIVATE)
    private val script by lazy { context.assets.open("allspace.js").bufferedReader().use { it.readText() } }

    init {
        runCatching {
            val array = JSONArray(prefs.getString("messages", "[]"))
            for (i in 0 until array.length()) {
                val o = array.getJSONObject(i)
                val saved = SpaceStatus.valueOf(o.getString("status"))
                messages.add(
                    SpaceMessage(
                        id = nextId++,
                        accountId = o.optString("accountId").ifBlank { null },
                        author = o.getString("author"),
                        text = o.getString("text"),
                        status = if (saved == SpaceStatus.PENDING) SpaceStatus.FAILED else saved
                    )
                )
            }
        }
    }

    fun eligible(accounts: List<MuseAccount>): List<MuseAccount> =
        accounts.filter { it.enabled && it.platform != AiPlatform.FLOW }

    fun participants(accounts: List<MuseAccount>): List<MuseAccount> =
        eligible(accounts).filter { it.id !in excludedIds }.take(MAX_PARTICIPANTS)

    fun toggleParticipant(accountId: String) {
        excludedIds = if (accountId in excludedIds) excludedIds - accountId else excludedIds + accountId
    }

    /** Kirim pesan pengguna, lalu biarkan para AI saling menanggapi sebanyak [replyRounds] kali. */
    fun send(text: String, members: List<MuseAccount>, replyRounds: Int) {
        val clean = text.trim()
        if (clean.isEmpty() || members.isEmpty() || running) return
        add(null, "Kamu", clean)
        start {
            val first = runRound(members) { me ->
                val others = members.filter { it.id != me.id }
                if (others.isEmpty()) clean
                else "Kamu ikut ruang diskusi bersama ${others.joinToString { it.label }}. Jawab dengan ringkas.\n\nPesan dari pengguna: $clean"
            }
            var latest = first
            repeat(replyRounds) { latest = discuss(members, latest) }
        }
    }

    /** Satu putaran tambahan dari jawaban terakhir tiap AI. */
    fun continueDiscussion(members: List<MuseAccount>) {
        if (running) return
        val latest = latestReplies(members)
        if (latest.size < 2) return
        start { discuss(members, latest) }
    }

    fun latestReplies(members: List<MuseAccount>): Map<String, String> =
        members.mapNotNull { account ->
            messages.lastOrNull { it.accountId == account.id && it.status == SpaceStatus.DONE }
                ?.let { account.id to it.text }
        }.toMap()

    fun stop() {
        session?.cancel()
        turns.values.forEach { it.cancel() }
    }

    /** Dipanggil saat sebuah akun dimatikan, direset, atau dihapus. */
    fun drop(accountId: String) {
        turns[accountId]?.cancel()
    }

    fun clear() {
        stop()
        messages.clear()
        save()
    }

    private fun start(block: suspend CoroutineScope.() -> Unit) {
        running = true
        session = scope.launch {
            try {
                block()
            } finally {
                running = false
                activeIds = emptySet()
                for (i in messages.indices) {
                    if (messages[i].status == SpaceStatus.PENDING) {
                        messages[i] = messages[i].copy(
                            status = SpaceStatus.FAILED,
                            text = messages[i].text.ifBlank { "Dihentikan" }
                        )
                    }
                }
                save()
            }
        }
    }

    private suspend fun discuss(members: List<MuseAccount>, previous: Map<String, String>): Map<String, String> {
        val speakers = members.filter { m -> previous.keys.any { it != m.id } }
        if (previous.size < 2) return previous
        return runRound(speakers) { me ->
            val others = members.filter { it.id != me.id && it.id in previous }
                .joinToString("\n\n") { "${it.label}: ${previous.getValue(it.id).take(1500)}" }
            "Jawaban peserta lain di ruang diskusi:\n\n$others\n\nTanggapi dengan ringkas: mana yang kamu setuju, mana yang tidak, dan apa yang perlu ditambah."
        }
    }

    private suspend fun runRound(members: List<MuseAccount>, prompt: (MuseAccount) -> String): Map<String, String> {
        val results = mutableMapOf<String, String>()
        activeIds = members.map { it.id }.toSet()
        val jobs = members.map { account ->
            val messageId = add(account.id, account.label, "", SpaceStatus.PENDING)
            scope.launch {
                try {
                    turn(account, prompt(account), messageId)?.let { results[account.id] = it }
                } catch (e: CancellationException) {
                    update(messageId) { it.copy(status = SpaceStatus.FAILED, text = it.text.ifBlank { "Dihentikan" }) }
                    throw e
                } catch (e: Exception) {
                    fail(messageId, "Gagal membuka halaman ${account.platform.label}.")
                }
            }.also { turns[account.id] = it }
        }
        try {
            jobs.joinAll()
        } finally {
            jobs.forEach { it.cancel() }
            turns.clear()
        }
        save()
        return results
    }

    private suspend fun turn(account: MuseAccount, prompt: String, messageId: Long): String? {
        val webView = webViewFor(account)
        val platform = account.platform.id

        var state: JSONObject? = null
        for (attempt in 0 until 30) {
            delay(1000)
            state = read(webView, platform, prompt)
            if (state?.optBoolean("ready") == true) break
        }
        if (state?.optBoolean("ready") != true) {
            return fail(messageId, "Kolom chat tidak ditemukan. Buka akunnya, pastikan sudah login.")
        }
        delay(1500)
        val before = read(webView, platform, prompt) ?: state
        val oldCount = before.optInt("count")
        val oldLast = before.optString("last")

        if (call(webView, "fill(${JSONObject.quote(prompt)})")?.optBoolean("ok") != true) {
            return fail(messageId, "Pesan tidak bisa diketik di halaman ini.")
        }
        delay(900)
        call(webView, "submit(false)")
        delay(1800)
        if (!read(webView, platform, prompt)?.optString("pending").isNullOrBlank()) {
            call(webView, "submit(true)")
            delay(1800)
            if (!read(webView, platform, prompt)?.optString("pending").isNullOrBlank()) {
                return fail(messageId, "Tombol kirim tidak ditemukan. Kirim manual dari akunnya.")
            }
        }

        var previous = ""
        var stable = 0
        repeat(120) {
            delay(1500)
            val now = read(webView, platform, prompt) ?: return@repeat
            val last = now.optString("last")
            if (last.isBlank() || (now.optInt("count") <= oldCount && last == oldLast)) return@repeat
            stable = if (last == previous) stable + 1 else 0
            previous = last
            update(messageId) { it.copy(text = last) }
            if ((stable >= 3 && !now.optBoolean("busy")) || stable >= 14) {
                update(messageId) { it.copy(status = SpaceStatus.DONE) }
                return last
            }
        }
        if (previous.isNotBlank()) {
            update(messageId) { it.copy(status = SpaceStatus.DONE) }
            return previous
        }
        return fail(messageId, "Balasan tidak terbaca. Buka akunnya untuk melihat.")
    }

    private suspend fun read(webView: WebView, platform: String, sent: String): JSONObject? =
        call(webView, "state(${JSONObject.quote(platform)}, ${JSONObject.quote(sent)})")

    private suspend fun call(webView: WebView, expression: String): JSONObject? = withTimeoutOrNull(5000) {
        suspendCancellableCoroutine { continuation ->
            webView.evaluateJavascript("$script;window.__space.$expression") { raw ->
                val parsed = runCatching { JSONObject(JSONTokener(raw).nextValue() as String) }.getOrNull()
                if (continuation.isActive) continuation.resume(parsed)
            }
        }
    }

    private fun add(accountId: String?, author: String, text: String, status: SpaceStatus = SpaceStatus.DONE): Long {
        val id = nextId++
        messages.add(SpaceMessage(id, accountId, author, text, status))
        while (messages.size > 200) messages.removeAt(0)
        save()
        return id
    }

    private fun update(id: Long, transform: (SpaceMessage) -> SpaceMessage) {
        val index = messages.indexOfFirst { it.id == id }
        if (index >= 0) messages[index] = transform(messages[index])
    }

    private fun fail(id: Long, reason: String): String? {
        update(id) { it.copy(text = reason, status = SpaceStatus.FAILED) }
        return null
    }

    private fun save() {
        val array = JSONArray()
        messages.forEach {
            array.put(
                JSONObject()
                    .put("accountId", it.accountId.orEmpty())
                    .put("author", it.author)
                    .put("text", it.text)
                    .put("status", it.status.name)
            )
        }
        prefs.edit().putString("messages", array.toString()).apply()
    }

    companion object {
        const val MAX_PARTICIPANTS = 6
    }
}
