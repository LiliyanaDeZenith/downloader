@file:OptIn(UnstableApi::class)

package id.netleszetsu.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.animation.core.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay

@Composable
fun rememberPlayer(url: String, muted: Boolean): ExoPlayer {
    val ctx = LocalContext.current
    val p = remember(url) {
        ExoPlayer.Builder(ctx).build().apply {
            setMediaItem(MediaItem.fromUri(url)); repeatMode = Player.REPEAT_MODE_ONE
            volume = if (muted) 0f else 1f; prepare()
        }
    }
    val owner = LocalLifecycleOwner.current
    DisposableEffect(p, owner) {
        val o = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_PAUSE) p.pause() }
        owner.lifecycle.addObserver(o)
        onDispose { owner.lifecycle.removeObserver(o); p.release() }
    }
    return p
}

@Composable
fun VideoBox(p: ExoPlayer, controller: Boolean, modifier: Modifier = Modifier, zoom: Boolean = false) {
    AndroidView(
        factory = { c ->
            PlayerView(c).apply {
                player = p; useController = controller
                resizeMode = if (zoom) AspectRatioFrameLayout.RESIZE_MODE_ZOOM else AspectRatioFrameLayout.RESIZE_MODE_FIT
            }
        },
        update = { it.player = p },
        modifier = modifier,
    )
}

/** Preview video biasa (ada suaranya + kontrol) */
@Composable
fun VideoPreview(url: String) {
    val p = rememberPlayer(url, false)
    VideoBox(p, true, Modifier.fillMaxWidth().aspectRatio(9f / 14f).background(Color.Black))
}

/** Mode audio: suara dari MP3, layarnya muter video link (dibisuin) jadi background */
@Composable
fun AudioBg(video: String, audio: String) {
    val vp = rememberPlayer(video, true)
    val ap = rememberPlayer(audio, false)
    var playing by remember { mutableStateOf(false) }
    var pos by remember { mutableStateOf(0f) }
    var drag by remember { mutableStateOf(false) }
    DisposableEffect(ap, vp) {
        val l = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) { playing = isPlaying; vp.playWhenReady = isPlaying }
        }
        ap.addListener(l)
        onDispose { ap.removeListener(l) }
    }
    LaunchedEffect(ap) {
        while (true) { if (!drag && ap.duration > 0) pos = ap.currentPosition.toFloat() / ap.duration; delay(250) }
    }
    Box(Modifier.fillMaxWidth().aspectRatio(9f / 13f).background(Color.Black)) {
        VideoBox(vp, false, Modifier.fillMaxSize(), zoom = true)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f)))))
        Column(Modifier.align(Alignment.BottomCenter).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            EqBars(playing && LocalFx.current, Modifier.height(30.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                FilledIconButton(onClick = { if (playing) ap.pause() else ap.play() }) {
                    Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, null)
                }
                Slider(
                    value = pos, onValueChange = { drag = true; pos = it },
                    onValueChangeFinished = {
                        val d = ap.duration
                        if (d > 0) { val t = (pos * d).toLong(); ap.seekTo(t); vp.seekTo(t) }
                        drag = false
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/** Efek equalizer yang joget pas audio muter */
@Composable
fun EqBars(active: Boolean, modifier: Modifier = Modifier) {
    val tr = rememberInfiniteTransition(label = "eq")
    val hs = List(5) { i -> tr.animateFloat(0.2f, 1f, infiniteRepeatable(tween(400 + i * 130), RepeatMode.Reverse), label = "b$i") }
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom) {
        hs.forEach { h ->
            Box(Modifier.width(5.dp).height((if (active) 28f * h.value else 6f).dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
        }
    }
}
