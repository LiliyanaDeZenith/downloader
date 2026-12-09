package id.netleszetsu.app

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.util.UUID
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Semua data (akun, setelan, riwayat) disimpen LOKAL di HP. Nggak ada server akun. */
class Store(ctx: Context) {
    private val sp = ctx.getSharedPreferences("netl", Context.MODE_PRIVATE)

    fun s(k: String, d: String = "") = sp.getString(k, d) ?: d
    fun b(k: String, d: Boolean) = sp.getBoolean(k, d)
    fun put(k: String, v: Any) = sp.edit { when (v) { is String -> putString(k, v); is Boolean -> putBoolean(k, v); else -> Unit } }

    // ---- akun ----
    private fun users() = JSONArray(s("users", "[]"))

    fun register(n: String, p: String): Boolean {
        val a = users()
        for (i in 0 until a.length()) if (a.getJSONObject(i).getString("n").equals(n, true)) return false
        val salt = UUID.randomUUID().toString()
        a.put(JSONObject().put("n", n).put("s", salt).put("h", pw(p, salt)))
        put("users", a.toString()); return true
    }

    fun login(n: String, p: String): String? {
        val a = users()
        for (i in 0 until a.length()) {
            val o = a.getJSONObject(i)
            if (o.getString("n").equals(n, true) && o.getString("h") == pw(p, o.getString("s"))) return o.getString("n")
        }
        return null
    }

    fun deleteUser(n: String) {
        val a = users(); val b = JSONArray()
        for (i in 0 until a.length()) if (!a.getJSONObject(i).getString("n").equals(n, true)) b.put(a.getJSONObject(i))
        put("users", b.toString())
        sp.edit { remove("h_$n"); remove("pn_$n"); remove("pb_$n"); remove("lic_$n") }
    }

    // ---- riwayat ----
    fun hist(u: String): List<Hist> {
        val a = JSONArray(s("h_$u", "[]"))
        return List(a.length()) { a.getJSONObject(it).let { o ->
            Hist(o.optString("t"), o.optString("a"), o.optString("c"), o.optString("l"), o.optString("k"), o.optString("u"), o.optLong("at"))
        } }
    }

    fun saveHist(u: String, l: List<Hist>) {
        val a = JSONArray()
        l.forEach { a.put(JSONObject().put("t", it.title).put("a", it.author).put("c", it.cover).put("l", it.link).put("k", it.type).put("u", it.uri).put("at", it.at)) }
        put("h_$u", a.toString())
    }

    companion object {
        /** Ganti salt ini sebelum rilis, samain di tools/keygen.py */
        const val LICENSE_SALT = "ganti-salt-ini"

        fun pw(p: String, salt: String): String {
            val k = PBEKeySpec(p.toCharArray(), salt.toByteArray(), 60000, 256)
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(k).encoded.joinToString("") { "%02x".format(it) }
        }

        /** Format kode: NETL-XXXX-YYYY, YYYY = 4 hex awal sha256(XXXX + salt) */
        fun validKey(k: String): Boolean {
            val p = k.trim().uppercase().split("-")
            if (p.size != 3 || p[0] != "NETL" || p[1].length != 4) return false
            val h = MessageDigest.getInstance("SHA-256").digest((p[1] + LICENSE_SALT).toByteArray()).joinToString("") { "%02x".format(it) }
            return h.take(4).uppercase() == p[2]
        }
    }
}
