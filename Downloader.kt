package id.netleszetsu.app
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore.*
import androidx.core.content.contentValuesOf
import kotlinx.coroutines.*
import okhttp3.*
import org.json.JSONObject

/** Patch downloader (maks 50 baris). Data dari API publik tikwm (pihak ketiga). */
object Downloader {
    private val http = OkHttpClient(); private const val HOST = "https://www.tikwm.com"
    private fun abs(p: String) = if (p.startsWith("/")) HOST + p else p
    private fun req(u: String) = Request.Builder().url(u).header("User-Agent", "Mozilla/5.0 Netleszetsu").build()
    private suspend fun api(path: String, link: String, extra: String = ""): JSONObject = withContext(Dispatchers.IO) {
        repeat(3) {
            val j = http.newCall(req("$HOST$path?url=${Uri.encode(link)}$extra")).execute().use { JSONObject(it.body!!.string()) }
            if (j.optInt("code", -1) == 0) return@withContext j.getJSONObject("data")
            if (!j.optString("msg").contains("limit", true)) throw IllegalStateException(j.optString("msg", "gagal"))
            delay(1200)
        }
        throw IllegalStateException("limit")
    }
    suspend fun fetch(link: String): Info {
        val d = api("/api/", link, "&hd=1"); val m = d.optJSONObject("music_info"); val a = d.optJSONObject("author")
        return Info(d.optString("id"), d.optString("title"), a?.optString("nickname").orEmpty(), abs(a?.optString("avatar").orEmpty()),
            abs(d.optString("cover")), abs(d.optString("play")), abs(d.optString("hdplay")), abs(d.optString("music")),
            m?.optString("title").orEmpty(), m?.optString("author").orEmpty(), d.optLong("play_count"), d.optLong("digg_count"),
            d.optLong("comment_count"), d.optLong("share_count"), link)
    }
    suspend fun comments(link: String, cursor: Int = 0): List<Comment> {
        val a = api("/api/comment/list/", link, "&count=30&cursor=$cursor").optJSONArray("comments") ?: return emptyList()
        return List(a.length()) { i -> a.getJSONObject(i).let { c -> Comment(c.optJSONObject("user")?.optString("nickname").orEmpty(), c.optString("text"), c.optLong("digg_count"), c.optLong("create_time")) } }
    }
    suspend fun save(ctx: Context, url: String, name: String, audio: Boolean, onProgress: (Float) -> Unit): Uri = withContext(Dispatchers.IO) {
        val col = if (audio) Audio.Media.EXTERNAL_CONTENT_URI else Video.Media.EXTERNAL_CONTENT_URI
        val uri = ctx.contentResolver.insert(col, contentValuesOf(MediaColumns.DISPLAY_NAME to name + if (audio) ".mp3" else ".mp4",
            MediaColumns.MIME_TYPE to if (audio) "audio/mpeg" else "video/mp4",
            MediaColumns.RELATIVE_PATH to (if (audio) Environment.DIRECTORY_MUSIC else Environment.DIRECTORY_MOVIES) + "/Netleszetsu")) ?: throw IllegalStateException("MediaStore error")
        try { http.newCall(req(url)).execute().use { r ->
            if (!r.isSuccessful) throw IllegalStateException("HTTP ${r.code}")
            val total = r.body!!.contentLength().toFloat(); var done = 0L; val buf = ByteArray(32768)
            ctx.contentResolver.openOutputStream(uri)!!.use { o -> r.body!!.byteStream().use { i -> var n = i.read(buf)
                while (n >= 0) { o.write(buf, 0, n); done += n; if (total > 0) onProgress(done / total); n = i.read(buf) } } }
        } } catch (e: Exception) { ctx.contentResolver.delete(uri, null, null); throw e }
        uri
    }
}
