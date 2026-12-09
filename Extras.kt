package id.netleszetsu.app

import android.annotation.SuppressLint
import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

object Extras {
    private val http = OkHttpClient()

    /** Kenali lagu beneran lewat AudD (butuh token sendiri, gratis ada trial). */
    suspend fun recognize(audioUrl: String, token: String): String? = withContext(Dispatchers.IO) {
        val body = FormBody.Builder().add("url", audioUrl).add("api_token", token).build()
        http.newCall(Request.Builder().url("https://api.audd.io/").post(body).build()).execute().use { r ->
            val res = JSONObject(r.body!!.string()).optJSONObject("result") ?: return@use null
            val album = res.optString("album")
            res.optString("title") + " - " + res.optString("artist") + if (album.isBlank()) "" else " ($album)"
        }
    }

    @SuppressLint("MissingPermission")
    fun notify(ctx: Context, title: String, text: String) {
        val nm = NotificationManagerCompat.from(ctx)
        if (!nm.areNotificationsEnabled()) return
        nm.createNotificationChannel(NotificationChannelCompat.Builder("dl", NotificationManagerCompat.IMPORTANCE_DEFAULT).setName("Download").build())
        val n = NotificationCompat.Builder(ctx, "dl").setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle(title).setContentText(text).setAutoCancel(true).build()
        nm.notify((System.currentTimeMillis() % 100000).toInt(), n)
    }

    fun buzz(ctx: Context) {
        ctx.getSystemService(Vibrator::class.java)?.vibrate(VibrationEffect.createOneShot(80, VibrationEffect.DEFAULT_AMPLITUDE))
    }
}
