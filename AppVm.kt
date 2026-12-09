package id.netleszetsu.app

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.io.IOException

enum class Scr { WELCOME, AUTH, MAIN, COMMENTS, PROFILE, NOTIF, PRIVACY, LICENSE, LANG, ANNOUNCE, ABOUT }

class AppVm(private val app: Application) : AndroidViewModel(app) {
    private val st = Store(app)

    // ---- setelan (kesimpen terus) ----
    var user by mutableStateOf(st.s("session").takeIf { it.isNotEmpty() })
    var lang by mutableStateOf(st.s("lang", "id"))
    var style by mutableStateOf(Style.of(st.s("style", "claude")))
    var mode by mutableStateOf(st.s("mode", "system"))
    var fx by mutableStateOf(st.b("fx", true))
    var notif by mutableStateOf(st.b("notif", true))
    var vibrate by mutableStateOf(st.b("vib", true))
    var saveHist by mutableStateOf(st.b("savehist", true))
    var token by mutableStateOf(st.s("audd"))

    // ---- data per akun ----
    var name by mutableStateOf("")
    var bio by mutableStateOf("")
    var license by mutableStateOf("")
    var imgVer by mutableStateOf(0)
    val hist = mutableStateListOf<Hist>()

    // ---- navigasi ----
    val stack = mutableStateListOf(Scr.WELCOME)
    val top: Scr get() = stack[stack.lastIndex]
    var tab by mutableStateOf(0)

    // ---- beranda ----
    var link by mutableStateOf("")
    var info by mutableStateOf<Info?>(null)
    var loading by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)
    var progress by mutableStateOf<Float?>(null)
    var previewAudio by mutableStateOf(false)
    var recog by mutableStateOf<String?>(null)
    var recogBusy by mutableStateOf(false)
    var toast by mutableStateOf<String?>(null)

    // ---- komentar ----
    val comments = mutableStateListOf<Comment>()
    var cLoading by mutableStateOf(false)
    var cMore by mutableStateOf(true)
    var cErr by mutableStateOf<String?>(null)

    private var pending = false

    init { if (user != null) loadUser() }

    // ---------- helper ----------
    private fun me() = user ?: ""
    private fun tr(k: String) = I18n.get(lang, k)
    fun displayName(): String = name.ifBlank { user ?: "Guest" }
    val isPro: Boolean get() = Store.validKey(license)
    fun imgFile(kind: String) = File(app.filesDir, "${kind}_${me()}.jpg")
    fun errText(k: String) = if (k.startsWith("e_")) tr(k) else k
    private fun err(e: Exception) = when {
        e.message == "limit" -> "e_limit"
        e is IOException -> "e_net"
        else -> e.message ?: "error"
    }

    // ---------- navigasi ----------
    fun go(s: Scr) { stack.add(s) }
    fun back() { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    private fun reset(s: Scr) { stack.clear(); stack.add(s) }
    fun afterWelcome() { if (top == Scr.WELCOME) { reset(if (user == null) Scr.AUTH else Scr.MAIN); consume() } }
    private fun consume() { if (pending && user != null && link.isNotBlank()) { pending = false; tab = 0; check() } }

    /** Link yang masuk dari menu Bagikan TikTok */
    fun incoming(text: String) {
        link = text; pending = true
        if (user != null && top != Scr.WELCOME) { reset(Scr.MAIN); consume() }
    }

    // ---------- akun ----------
    private fun enter(n: String) { user = n; st.put("session", n); loadUser(); reset(Scr.MAIN); consume() }

    private fun loadUser() {
        val n = me()
        name = st.s("pn_$n"); bio = st.s("pb_$n"); license = st.s("lic_$n")
        hist.clear(); hist.addAll(st.hist(n)); imgVer++
    }

    fun login(n: String, p: String): String? {
        if (n.length < 3) return "e_user"
        if (p.length < 6) return "e_pass"
        val who = st.login(n, p) ?: return "e_wrong"
        enter(who); return null
    }

    fun register(n: String, p: String): String? {
        if (n.length < 3) return "e_user"
        if (p.length < 6) return "e_pass"
        if (!st.register(n, p)) return "e_exists"
        enter(n); return null
    }

    fun logout() {
        user = null; st.put("session", "")
        info = null; link = ""; error = null; comments.clear(); hist.clear()
        name = ""; bio = ""; license = ""; tab = 0
        reset(Scr.AUTH)
    }

    fun deleteAccount() {
        val n = me()
        st.deleteUser(n)
        File(app.filesDir, "avatar_$n.jpg").delete(); File(app.filesDir, "banner_$n.jpg").delete()
        logout()
    }

    // ---------- setelan ----------
    fun setLang(v: String) { lang = v; st.put("lang", v) }
    fun setStyle(v: Style) { style = v; st.put("style", v.key) }
    fun setMode(v: String) { mode = v; st.put("mode", v) }
    fun setFx(v: Boolean) { fx = v; st.put("fx", v) }
    fun setNotif(v: Boolean) { notif = v; st.put("notif", v) }
    fun setVib(v: Boolean) { vibrate = v; st.put("vib", v) }
    fun setSaveHist(v: Boolean) { saveHist = v; st.put("savehist", v) }
    fun setToken(v: String) { token = v; st.put("audd", v.trim()) }

    fun saveProfile(n: String, b: String) {
        name = n.trim(); bio = b.trim()
        st.put("pn_${me()}", name); st.put("pb_${me()}", bio)
        toast = tr("profile_saved")
    }

    fun activate(k: String) {
        val ok = Store.validKey(k)
        if (ok) { license = k.trim().uppercase(); st.put("lic_${me()}", license) }
        toast = tr(if (ok) "l_ok" else "l_bad")
    }

    fun setImage(kind: String, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                app.contentResolver.openInputStream(uri)?.use { i -> imgFile(kind).outputStream().use { o -> i.copyTo(o) } }
                imgVer++
            } catch (e: Exception) { toast = e.message }
        }
    }

    // ---------- downloader ----------
    fun check() {
        val u = Regex("""https?://\S+""").find(link)?.value
        if (u == null || !u.contains("tiktok", true)) { error = "e_link"; return }
        loading = true; error = null; info = null; recog = null; previewAudio = false
        comments.clear(); cMore = true
        viewModelScope.launch {
            try { info = Downloader.fetch(u) } catch (e: Exception) { error = err(e) } finally { loading = false }
        }
    }

    /** kind: "v" video, "hd" video HD, "a" audio MP3 */
    fun download(kind: String) {
        val i = info ?: return
        if (progress != null) return
        val url = when (kind) { "hd" -> i.hd; "a" -> i.audio; else -> i.video }
        val audio = kind == "a"
        progress = 0f; error = null
        viewModelScope.launch {
            try {
                val base = (i.author + "_" + i.id).replace(Regex("[^A-Za-z0-9_-]"), "_")
                val uri = Downloader.save(app, url, base + if (kind == "hd") "_HD" else "", audio) { progress = it }
                addHist(i, if (audio) "audio" else "video", uri.toString())
                toast = tr("saved")
                if (notif) Extras.notify(app, tr("n_title"), tr("n_body"))
                if (vibrate) Extras.buzz(app)
            } catch (e: Exception) { error = err(e) } finally { progress = null }
        }
    }

    fun recognize() {
        val i = info ?: return
        if (token.isBlank()) { toast = tr("song_token"); return }
        recogBusy = true
        viewModelScope.launch {
            try { recog = Extras.recognize(i.audio, token.trim()) ?: tr("song_none") }
            catch (e: Exception) { recog = tr("song_none") }
            finally { recogBusy = false }
        }
    }

    fun loadComments() {
        val i = info ?: return
        if (cLoading) return
        cLoading = true; cErr = null
        viewModelScope.launch {
            try {
                val l = Downloader.comments(i.link, comments.size)
                comments.addAll(l); cMore = l.size >= 20
            } catch (e: Exception) { cErr = errText(err(e)); cMore = false } finally { cLoading = false }
        }
    }

    // ---------- riwayat ----------
    private fun addHist(i: Info, type: String, uri: String) {
        if (!saveHist) return
        hist.add(0, Hist(i.title, i.author, i.cover, i.link, type, uri, System.currentTimeMillis()))
        st.saveHist(me(), hist.toList())
    }

    fun clearHist() { hist.clear(); st.saveHist(me(), emptyList()) }
    fun delHist(h: Hist) { hist.remove(h); st.saveHist(me(), hist.toList()) }
    fun reopen(h: Hist) { link = h.link; tab = 0; check() }
}
