package id.netleszetsu.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage

// ============ GAMBAR PROFIL ============

@Composable
fun BannerImg(vm: AppVm, modifier: Modifier) {
    val ver = vm.imgVer
    val f = remember(ver, vm.user) { vm.imgFile("banner").takeIf { it.exists() } }
    if (f != null) AsyncImage(f, null, modifier, contentScale = ContentScale.Crop)
    else Image(painterResource(R.drawable.banner), null, modifier, contentScale = ContentScale.Crop)
}

@Composable
fun Avatar(vm: AppVm, size: Dp) {
    val ver = vm.imgVer
    val f = remember(ver, vm.user) { vm.imgFile("avatar").takeIf { it.exists() } }
    Box(Modifier.size(size).clip(CircleShape).background(MaterialTheme.colorScheme.primary), Alignment.Center) {
        if (f != null) AsyncImage(f, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else Text(vm.displayName().take(1).uppercase(), color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
    }
}

// ============ SETELAN ============

@Composable
fun SettingsScr(vm: AppVm) {
    var ask by remember { mutableStateOf(false) }
    LazyColumn(
        Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(
                Modifier.fillMaxWidth().clickable { vm.go(Scr.PROFILE) }, shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                BannerImg(vm, Modifier.fillMaxWidth().height(96.dp))
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Avatar(vm, 56.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(vm.displayName(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            vm.bio.ifBlank { "@" + (vm.user ?: "") }, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (vm.isPro) AssistChip(onClick = {}, label = { Text(t("l_pro")) })
                }
            }
        }
        item {
            Panel {
                Text(t("theme"), fontWeight = FontWeight.SemiBold)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Style.values().forEach { s ->
                        FilterChip(
                            selected = vm.style == s, onClick = { vm.setStyle(s) }, label = { Text(t("theme_" + s.key)) },
                            leadingIcon = { Box(Modifier.size(12.dp).clip(CircleShape).background(colors(s, false).primary)) },
                        )
                    }
                }
                Text(t("mode"), fontWeight = FontWeight.SemiBold)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("system", "light", "dark").forEach { m ->
                        FilterChip(selected = vm.mode == m, onClick = { vm.setMode(m) }, label = { Text(t("mode_$m")) })
                    }
                }
                SettingRow(
                    Icons.Default.AutoAwesome, t("effects"), t("effects_sub"),
                    trailing = { Switch(vm.fx, { vm.setFx(it) }) },
                )
            }
        }
        item {
            Panel {
                SettingRow(Icons.Default.Person, t("profile"), onClick = { vm.go(Scr.PROFILE) })
                SettingRow(Icons.Default.Notifications, t("notif"), onClick = { vm.go(Scr.NOTIF) })
                SettingRow(Icons.Default.Lock, t("privacy"), onClick = { vm.go(Scr.PRIVACY) })
                SettingRow(Icons.Default.History, t("history"), onClick = { vm.tab = 1 })
                SettingRow(Icons.Default.VerifiedUser, t("license"), if (vm.isPro) t("l_pro") else t("l_free"), onClick = { vm.go(Scr.LICENSE) })
                SettingRow(Icons.Default.Language, t("language"), I18n.names[I18n.langs.indexOf(vm.lang).coerceAtLeast(0)], onClick = { vm.go(Scr.LANG) })
                SettingRow(Icons.Default.Campaign, t("announce"), onClick = { vm.go(Scr.ANNOUNCE) })
                SettingRow(Icons.Default.Info, t("about"), onClick = { vm.go(Scr.ABOUT) })
            }
        }
        item { Btn(t("logout"), { ask = true }, Modifier.fillMaxWidth(), Icons.Default.Logout, tonal = true) }
    }
    if (ask) AlertDialog(
        onDismissRequest = { ask = false }, title = { Text(t("logout")) }, text = { Text(t("logout_ask")) },
        confirmButton = { TextButton({ ask = false; vm.logout() }) { Text(t("yes")) } },
        dismissButton = { TextButton({ ask = false }) { Text(t("no")) } },
    )
}

// ============ PROFIL ============

@Composable
fun ProfileScr(vm: AppVm) {
    var name by remember { mutableStateOf(vm.name) }
    var bio by remember { mutableStateOf(vm.bio) }
    val pickA = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { u -> if (u != null) vm.setImage("avatar", u) }
    val pickB = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { u -> if (u != null) vm.setImage("banner", u) }
    val img = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Bar(t("profile")) { vm.back() }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            BannerImg(vm, Modifier.fillMaxWidth().height(130.dp).clip(MaterialTheme.shapes.large))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Btn(t("change_banner"), { pickB.launch(img) }, Modifier.weight(1f), Icons.Default.Image, tonal = true)
                Btn(t("change_avatar"), { pickA.launch(img) }, Modifier.weight(1f), Icons.Default.CameraAlt, tonal = true)
            }
            Box(Modifier.fillMaxWidth(), Alignment.Center) { Avatar(vm, 84.dp) }
            OutlinedTextField(
                name, { name = it }, Modifier.fillMaxWidth(), label = { Text(t("profile_name")) },
                singleLine = true, shape = MaterialTheme.shapes.medium,
            )
            OutlinedTextField(
                bio, { bio = it }, Modifier.fillMaxWidth(), label = { Text(t("profile_bio")) },
                maxLines = 3, shape = MaterialTheme.shapes.medium,
            )
            Btn(t("save"), { vm.saveProfile(name, bio) }, Modifier.fillMaxWidth(), Icons.Default.Check)
        }
    }
}

// ============ NOTIFIKASI ============

@Composable
fun NotifScr(vm: AppVm) {
    val ctx = LocalContext.current
    val perm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok -> vm.setNotif(ok) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Bar(t("notif")) { vm.back() }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Panel {
                SettingRow(
                    Icons.Default.Notifications, t("n_done"),
                    trailing = {
                        Switch(vm.notif, { on ->
                            val need = Build.VERSION.SDK_INT >= 33 &&
                                ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            if (on && need) perm.launch(Manifest.permission.POST_NOTIFICATIONS) else vm.setNotif(on)
                        })
                    },
                )
                SettingRow(Icons.Default.Vibration, t("n_vib"), trailing = { Switch(vm.vibrate, { vm.setVib(it) }) })
                Btn(
                    t("n_test"), { Extras.notify(ctx, t_(vm, "n_title"), t_(vm, "n_body")) },
                    Modifier.fillMaxWidth(), Icons.Default.Notifications, tonal = true,
                )
            }
        }
    }
}

private fun t_(vm: AppVm, k: String) = I18n.get(vm.lang, k)

// ============ PRIVASI ============

@Composable
fun PrivacyScr(vm: AppVm) {
    var del by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Bar(t("privacy")) { vm.back() }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Panel {
                SettingRow(Icons.Default.History, t("p_hist"), trailing = { Switch(vm.saveHist, { vm.setSaveHist(it) }) })
                Btn(t("p_clear"), { vm.clearHist() }, Modifier.fillMaxWidth(), Icons.Default.Delete, tonal = true)
            }
            Panel {
                OutlinedTextField(
                    vm.token, { vm.setToken(it) }, Modifier.fillMaxWidth(), label = { Text(t("p_token")) },
                    singleLine = true, shape = MaterialTheme.shapes.medium, visualTransformation = PasswordVisualTransformation(),
                )
                Text(t("p_note"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Btn(t("p_delete"), { del = true }, Modifier.fillMaxWidth(), Icons.Default.Delete)
        }
    }
    if (del) AlertDialog(
        onDismissRequest = { del = false }, title = { Text(t("p_delete")) }, text = { Text(t("p_delete_ask")) },
        confirmButton = { TextButton({ del = false; vm.deleteAccount() }) { Text(t("yes")) } },
        dismissButton = { TextButton({ del = false }) { Text(t("no")) } },
    )
}

// ============ LICENSE ============

@Composable
fun LicenseScr(vm: AppVm) {
    var key by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Bar(t("license")) { vm.back() }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Panel {
                Text(t("l_status"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    if (vm.isPro) t("l_pro") else t("l_free"), style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary,
                )
                if (!vm.isPro) {
                    OutlinedTextField(
                        key, { key = it }, Modifier.fillMaxWidth(), label = { Text(t("l_key")) },
                        placeholder = { Text("NETL-XXXX-XXXX") }, singleLine = true, shape = MaterialTheme.shapes.medium,
                    )
                    Btn(t("l_activate"), { vm.activate(key) }, Modifier.fillMaxWidth(), Icons.Default.VerifiedUser, enabled = key.isNotBlank())
                }
            }
            Panel {
                Text(t("l_oss"), fontWeight = FontWeight.SemiBold)
                Text("Jetpack Compose, Media3 ExoPlayer, Coil, OkHttp - Apache License 2.0", style = MaterialTheme.typography.bodySmall)
                Text(t("l_terms"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ============ BAHASA ============

@Composable
fun LangScr(vm: AppVm) {
    Column(Modifier.fillMaxSize()) {
        Bar(t("language")) { vm.back() }
        Column(Modifier.padding(16.dp)) {
            Panel {
                I18n.langs.forEachIndexed { i, code ->
                    Row(
                        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).clickable { vm.setLang(code) }.padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(vm.lang == code, { vm.setLang(code) })
                        Spacer(Modifier.width(8.dp))
                        Text(I18n.names[i])
                    }
                }
            }
        }
    }
}

// ============ PEMBERITAHUAN ============

@Composable
fun AnnounceScr(vm: AppVm) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Bar(t("announce")) { vm.back() }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(1, 2, 3).forEach { n ->
                Panel {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Campaign, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text(t("ann${n}_t"), fontWeight = FontWeight.Bold)
                    }
                    Text(t("ann${n}_b"))
                }
            }
        }
    }
}

// ============ TENTANG ============

@Composable
fun AboutScr(vm: AppVm) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Bar(t("about")) { vm.back() }
        Column(
            Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Image(painterResource(R.mipmap.ic_launcher), null, Modifier.size(96.dp).clip(RoundedCornerShape(22.dp)))
            Text("Netleszetsu", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(t("version") + " " + APP_VERSION, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(t("about_body"), textAlign = TextAlign.Center)
            Text(t("about_credit"), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
