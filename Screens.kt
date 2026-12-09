package id.netleszetsu.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ============ ROOT ============

@Composable
fun App(vm: AppVm) {
    val sys = isSystemInDarkTheme()
    val dark = when (vm.mode) { "dark" -> true; "light" -> false; else -> sys }
    val act = LocalContext.current as ComponentActivity
    SideEffect {
        val tp = android.graphics.Color.TRANSPARENT
        act.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(tp, tp) { dark },
            navigationBarStyle = SystemBarStyle.auto(tp, tp) { dark },
        )
    }
    CompositionLocalProvider(LocalFx provides vm.fx, LocalStyle provides vm.style, LocalLang provides vm.lang) {
        MaterialTheme(colorScheme = colors(vm.style, dark), shapes = shapesFor(vm.style), typography = typoFor(vm.style)) {
            Root(vm)
        }
    }
}

@Composable
fun Root(vm: AppVm) {
    val fx = vm.fx
    val snack = remember { SnackbarHostState() }
    LaunchedEffect(vm.toast) { vm.toast?.let { snack.showSnackbar(it); vm.toast = null } }
    BackHandler(vm.stack.size > 1) { vm.back() }
    Box(Modifier.fillMaxSize()) {
        FxBg(fx)
        Box(Modifier.fillMaxSize().safeDrawingPadding()) {
            AnimatedContent(
                targetState = vm.top,
                transitionSpec = {
                    if (fx) (fadeIn(tween(260)) + slideInHorizontally(tween(260)) { it / 10 }) togetherWith fadeOut(tween(120))
                    else EnterTransition.None togetherWith ExitTransition.None
                },
                label = "nav",
            ) { s ->
                when (s) {
                    Scr.WELCOME -> WelcomeScr(vm)
                    Scr.AUTH -> AuthScr(vm)
                    Scr.MAIN -> MainScr(vm)
                    Scr.COMMENTS -> CommentsScr(vm)
                    Scr.PROFILE -> ProfileScr(vm)
                    Scr.NOTIF -> NotifScr(vm)
                    Scr.PRIVACY -> PrivacyScr(vm)
                    Scr.LICENSE -> LicenseScr(vm)
                    Scr.LANG -> LangScr(vm)
                    Scr.ANNOUNCE -> AnnounceScr(vm)
                    Scr.ABOUT -> AboutScr(vm)
                }
            }
            val low = vm.top == Scr.MAIN && vm.style != Style.PC
            SnackbarHost(snack, Modifier.align(Alignment.BottomCenter).padding(bottom = if (low) 76.dp else 12.dp))
        }
    }
}

// ============ SAMBUTAN & LOGIN ============

@Composable
fun WelcomeScr(vm: AppVm) {
    val fx = LocalFx.current
    val full = t("welcome")
    var shown by remember { mutableStateOf(if (fx) "" else full) }
    val sc = remember { Animatable(if (fx) 0.6f else 1f) }
    LaunchedEffect(Unit) { if (fx) sc.animateTo(1f, spring(dampingRatio = 0.45f)) }
    LaunchedEffect(full) {
        if (fx) { shown = ""; for (ch in full) { shown += ch; delay(40) } } else shown = full
        delay(1300)
        vm.afterWelcome()
    }
    Column(
        Modifier.fillMaxSize().clickable { vm.afterWelcome() }.padding(32.dp),
        verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painterResource(R.mipmap.ic_launcher), null,
            Modifier.size(112.dp).graphicsLayer { scaleX = sc.value; scaleY = sc.value }.clip(RoundedCornerShape(26.dp)),
        )
        Spacer(Modifier.height(24.dp))
        Text(shown, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text(t("welcome_sub"), color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(28.dp))
        Btn(t("start"), { vm.afterWelcome() }, icon = Icons.Default.ArrowForward)
    }
}

@Composable
fun AuthScr(vm: AppVm) {
    var reg by remember { mutableStateOf(false) }
    var u by remember { mutableStateOf("") }
    var p by remember { mutableStateOf("") }
    var show by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painterResource(R.drawable.banner), null,
            Modifier.fillMaxWidth().height(140.dp).clip(MaterialTheme.shapes.large), contentScale = ContentScale.Crop,
        )
        Spacer(Modifier.height(16.dp))
        Text(t("welcome"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(t("auth_sub"), color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !reg, onClick = { reg = false; err = null }, label = { Text(t("login")) })
            FilterChip(selected = reg, onClick = { reg = true; err = null }, label = { Text(t("register")) })
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            u, { u = it }, Modifier.fillMaxWidth(), label = { Text(t("username")) },
            singleLine = true, shape = MaterialTheme.shapes.medium,
            leadingIcon = { Icon(Icons.Default.Person, null) },
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            p, { p = it }, Modifier.fillMaxWidth(), label = { Text(t("password")) },
            singleLine = true, shape = MaterialTheme.shapes.medium,
            visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton({ show = !show }) { Icon(if (show) Icons.Default.VisibilityOff else Icons.Default.Visibility, null) }
            },
        )
        err?.let { Text(I18n.get(vm.lang, it), color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
        Spacer(Modifier.height(16.dp))
        Btn(
            if (reg) t("register") else t("login"),
            { err = if (reg) vm.register(u.trim(), p) else vm.login(u.trim(), p) },
            Modifier.fillMaxWidth(), Icons.Default.Person,
        )
    }
}

// ============ HALAMAN UTAMA (nav bawah / rail untuk tema PC) ============

@Composable
fun MainScr(vm: AppVm) {
    val items = listOf(
        Triple(0, Icons.Default.Home, "nav_home"),
        Triple(1, Icons.Default.History, "nav_history"),
        Triple(2, Icons.Default.Settings, "nav_settings"),
    )
    val none = WindowInsets(0, 0, 0, 0)
    val body: @Composable () -> Unit = {
        Crossfade(vm.tab, animationSpec = tween(if (LocalFx.current) 250 else 0), label = "tab") { tb ->
            when (tb) { 0 -> Home(vm); 1 -> HistoryScr(vm); else -> SettingsScr(vm) }
        }
    }
    if (LocalStyle.current == Style.PC) {
        Row(Modifier.fillMaxSize()) {
            NavigationRail(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f), windowInsets = none) {
                items.forEach { (i, ic, k) ->
                    NavigationRailItem(selected = vm.tab == i, onClick = { vm.tab = i }, icon = { Icon(ic, null) }, label = { Text(t(k)) })
                }
            }
            Box(Modifier.weight(1f)) { body() }
        }
    } else {
        Scaffold(
            containerColor = Color.Transparent, contentWindowInsets = none,
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f), windowInsets = none) {
                    items.forEach { (i, ic, k) ->
                        NavigationBarItem(selected = vm.tab == i, onClick = { vm.tab = i }, icon = { Icon(ic, null) }, label = { Text(t(k)) })
                    }
                }
            },
        ) { pad -> Box(Modifier.padding(pad)) { body() } }
    }
}

// ============ BERANDA ============

@Composable
fun Home(vm: AppVm) {
    val clip = LocalClipboardManager.current
    LazyColumn(
        Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Box(Modifier.fillMaxWidth().height(150.dp).clip(MaterialTheme.shapes.large)) {
                BannerImg(vm, Modifier.fillMaxSize())
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f)))))
                Column(Modifier.align(Alignment.BottomStart).padding(14.dp)) {
                    Text("${t("hello")}, ${vm.displayName()}!", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(t("welcome_sub"), color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item {
            Panel {
                Text(t("home_hint"), fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    vm.link, { vm.link = it }, Modifier.fillMaxWidth(),
                    placeholder = { Text("https://vt.tiktok.com/...") }, maxLines = 3, shape = MaterialTheme.shapes.medium,
                    trailingIcon = { IconButton({ clip.getText()?.text?.let { vm.link = it } }) { Icon(Icons.Default.ContentPaste, null) } },
                )
                Btn(
                    if (vm.loading) t("checking") else t("check"), { vm.check() }, Modifier.fillMaxWidth(),
                    Icons.Default.Search, enabled = !vm.loading && vm.link.isNotBlank(),
                )
                vm.error?.let { Text(vm.errText(it), color = MaterialTheme.colorScheme.error) }
            }
        }
        if (vm.loading) item { Box(Modifier.fillMaxWidth(), Alignment.Center) { CircularProgressIndicator() } }
        vm.info?.let { i -> item { ResultCard(vm, i) } }
    }
}

@Composable
fun ResultCard(vm: AppVm, i: Info) {
    val busy = vm.progress != null
    Panel {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AsyncImage(i.cover, null, Modifier.size(84.dp).clip(MaterialTheme.shapes.medium), contentScale = ContentScale.Crop)
            Column(Modifier.weight(1f)) {
                Text(i.title.ifBlank { "TikTok" }, maxLines = 3, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                Text("@" + i.author, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Stat(Icons.Default.PlayArrow, fmt(i.plays)); Stat(Icons.Default.Favorite, fmt(i.likes))
            Stat(Icons.Default.Comment, fmt(i.comments)); Stat(Icons.Default.Share, fmt(i.shares))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !vm.previewAudio, onClick = { vm.previewAudio = false }, label = { Text(t("video")) },
                leadingIcon = { Icon(Icons.Default.Videocam, null, Modifier.size(18.dp)) },
            )
            FilterChip(
                selected = vm.previewAudio, onClick = { vm.previewAudio = true }, label = { Text(t("audio")) },
                leadingIcon = { Icon(Icons.Default.MusicNote, null, Modifier.size(18.dp)) },
            )
        }
        if (vm.previewAudio) AudioBg(i.video, i.audio) else VideoPreview(i.video)

        Btn(t("dl_video"), { vm.download("v") }, Modifier.fillMaxWidth(), Icons.Default.Download, enabled = !busy)
        if (i.hd.isNotBlank() && i.hd != i.video) Btn(t("dl_hd"), { vm.download("hd") }, Modifier.fillMaxWidth(), Icons.Default.Hd, enabled = !busy, tonal = true)
        Btn(t("dl_audio"), { vm.download("a") }, Modifier.fillMaxWidth(), Icons.Default.MusicNote, enabled = !busy, tonal = true)
        vm.progress?.let { pr ->
            LinearProgressIndicator(progress = { pr }, modifier = Modifier.fillMaxWidth())
            Text("${t("saving")} ${(pr * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
        }

        HorizontalDivider()
        Text(t("song"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.MusicNote, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text(
                if (i.musicTitle.isNotBlank()) i.musicTitle + " - " + i.musicAuthor else t("song_unknown"),
                fontWeight = FontWeight.Medium,
            )
        }
        Btn(
            if (vm.recogBusy) t("checking") else t("recognize"), { vm.recognize() },
            Modifier.fillMaxWidth(), Icons.Default.GraphicEq, enabled = !vm.recogBusy, tonal = true,
        )
        vm.recog?.let { Text(it, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold) }

        HorizontalDivider()
        Btn(
            t("comments") + " (" + fmt(i.comments) + ")", { vm.go(Scr.COMMENTS) },
            Modifier.fillMaxWidth(), Icons.Default.Comment, tonal = true,
        )
    }
}

// ============ KOMENTAR ============

@Composable
fun CommentsScr(vm: AppVm) {
    LaunchedEffect(Unit) { if (vm.comments.isEmpty()) vm.loadComments() }
    Column(Modifier.fillMaxSize()) {
        Bar(t("comments")) { vm.back() }
        LazyColumn(
            Modifier.weight(1f), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(vm.comments) { c ->
                Panel {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(34.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                            Alignment.Center,
                        ) { Text(c.user.take(1).uppercase(), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer) }
                        Spacer(Modifier.width(10.dp))
                        Text(c.user, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Stat(Icons.Default.Favorite, fmt(c.likes))
                    }
                    Text(c.text)
                }
            }
            item {
                Box(Modifier.fillMaxWidth(), Alignment.Center) {
                    when {
                        vm.cLoading -> CircularProgressIndicator()
                        vm.cErr != null -> Text(vm.cErr ?: "", color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                        vm.comments.isEmpty() -> Text(t("no_comments"))
                        vm.cMore -> Btn(t("more"), { vm.loadComments() }, icon = Icons.Default.Add, tonal = true)
                    }
                }
            }
        }
    }
}

// ============ RIWAYAT ============

@Composable
fun HistoryScr(vm: AppVm) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(t("history"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (vm.hist.isNotEmpty()) TextButton({ vm.clearHist() }) { Text(t("p_clear")) }
        }
        Spacer(Modifier.height(10.dp))
        if (vm.hist.isEmpty()) {
            Box(Modifier.fillMaxSize(), Alignment.Center) { Text(t("h_empty"), textAlign = TextAlign.Center) }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) { items(vm.hist) { h -> HistoryRow(vm, h) } }
        }
    }
}

@Composable
fun HistoryRow(vm: AppVm, h: Hist) {
    val ctx = LocalContext.current
    val df = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }
    Panel {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(h.cover, null, Modifier.size(64.dp).clip(MaterialTheme.shapes.medium), contentScale = ContentScale.Crop)
            Column(Modifier.weight(1f)) {
                Text(h.title.ifBlank { "TikTok" }, maxLines = 2, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                Text(
                    "@" + h.author + " - " + h.type + " - " + df.format(Date(h.at)),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Btn(t("h_open"), { openFile(ctx, h, vm) }, Modifier.weight(1f), Icons.Default.OpenInNew, tonal = true)
            Btn(t("h_again"), { vm.reopen(h) }, Modifier.weight(1f), Icons.Default.Search, tonal = true)
            IconButton({ vm.delHist(h) }) { Icon(Icons.Default.Delete, t("delete")) }
        }
    }
}

fun openFile(ctx: Context, h: Hist, vm: AppVm) {
    try {
        ctx.startActivity(
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(Uri.parse(h.uri), if (h.type == "audio") "audio/*" else "video/*")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),
        )
    } catch (e: Exception) { vm.toast = I18n.get(vm.lang, "h_noapp") }
}
