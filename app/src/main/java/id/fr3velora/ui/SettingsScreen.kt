package id.fr3velora
import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Icon as MaterialIcon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.InetSocketAddress
import java.net.Socket
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.fr3velora.service.DanaPaymentListener
import id.fr3velora.service.PaymentListenerPrefs
import kotlin.math.cos
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun SettingsScreen(vm: MainViewModel) {
    val ctx = LocalContext.current
    val account by CloudSync.state.collectAsStateWithLifecycle()
    val s by vm.settings.collectAsStateWithLifecycle()
    val portNotice by vm.portNotice.collectAsStateWithLifecycle()
    var port by remember(s.port) { mutableStateOf(s.port.toString()) }
    var startupCommand by remember(s.startupCommand) { mutableStateOf(s.startupCommand) }
    var startupDirectory by remember(s.startupDirectory) { mutableStateOf(s.startupDirectory) }
    var token by remember(s.token) { mutableStateOf(s.token) }
    var domain by remember(s.domain) { mutableStateOf(s.domain) }
    var showToken by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val dirty = port.toIntOrNull() != s.port ||
        startupCommand.trim() != s.startupCommand ||
        startupDirectory.trim() != s.startupDirectory ||
        normalizeToken(token) != s.token ||
        normalizeDomain(domain) != s.domain

    Column(
        Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CollapsibleGroup(
            title = "Teks & branding",
            subtitle = "Judul, welcome, role, kredit, LIVE",
            icon = Ic.PenLine,
            initiallyOpen = false,
        ) {
            BrandingSettingsPanel(s, vm)
        }

        CollapsibleGroup(
            title = "Host & tunnel",
            subtitle = "Port, token Cloudflare, auto-start",
            icon = Ic.Server,
            initiallyOpen = true,
        ) {
        Panel(compact = true) {
            SectionHead(Ic.Server, "Port aplikasi", "Alamat lokal Fr3velora", compact = true)
            Field(
                value = port,
                onChange = {
                    port = it.filter(Char::isDigit).take(5)
                    vm.clearPortNotice()
                },
                label = "Port aplikasi",
                icon = Ic.Hash,
                keyboard = KeyboardOptions(keyboardType = KeyboardType.Number),
                compact = true,
            )
            portNotice?.let { notice ->
                val noticeColor = if ("belum" in notice || "tidak bisa" in notice) Danger else Accent
                Banner(Ic.Alert, notice, noticeColor)
            }
        }

        Panel(compact = true) {
            SectionHead(Ic.Cloud, "Cloudflare Tunnel", "Token dan domain publik", compact = true)
            Field(
                value = token,
                onChange = { token = it },
                label = "Token tunnel",
                icon = Ic.Key,
                visual = if (showToken) VisualTransformation.None else PasswordVisualTransformation(),
                trailing = {
                    SmallAction(
                        if (showToken) Ic.EyeOff else Ic.Eye,
                        if (showToken) "Sembunyikan token" else "Tampilkan token",
                    ) { showToken = !showToken }
                },
                compact = true,
            )
            Field(
                value = domain,
                onChange = { domain = it },
                label = "Domain publik (opsional)",
                icon = Ic.Globe,
                placeholder = "web.contoh.com",
                compact = true,
            )
        }

        Panel(compact = true) {
            SectionHead(Ic.Terminal, "Saat HP menyala", "Perintah dan folder kerja", compact = true)
            Field(
                value = startupCommand,
                onChange = { startupCommand = it },
                label = "Perintah otomatis",
                icon = Ic.Terminal,
                placeholder = "npm start",
                compact = true,
            )
            Text("Opsional; berjalan setelah Linux siap.", fontSize = 12.sp, color = Text2, lineHeight = 14.sp)
            Field(
                value = startupDirectory,
                onChange = { startupDirectory = it },
                label = "Folder kerja",
                icon = Ic.Folder,
                placeholder = "kosong = /root",
                compact = true,
            )
            Text("Folder relatif dihitung dari /root.", fontSize = 12.sp, color = Text2, lineHeight = 14.sp)
            Text(
                "Saat boot, tab Auto-start ditambahkan dan tab tersimpan tetap ada (proses lamanya tidak dipulihkan). " +
                    "Jika Linux gagal disiapkan, Host tetap bisa menyala tanpa Terminal.",
                fontSize = 12.sp,
                color = Text2,
                lineHeight = 14.sp,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IconBadge(Ic.Power, Accent, size = 32.dp)
                Column(Modifier.weight(1f)) {
                    Text("Mulai saat HP restart", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Text1)
                    Text("Host + perintah Terminal setelah boot (bukan saat buka app)", fontSize = 12.sp, color = Text2)
                }
                Switch(
                    checked = s.autoStart,
                    onCheckedChange = { vm.setAutoStart(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Ink,
                        checkedTrackColor = Accent,
                        checkedBorderColor = Accent,
                        uncheckedThumbColor = Text2,
                        uncheckedTrackColor = Bg3,
                        uncheckedBorderColor = LineStrong,
                    ),
                )
            }
            AnimatedVisibility(visible = dirty) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    error?.let { Banner(Ic.Alert, it, Danger) }
                    Button(
                        onClick = {
                            val p = port.toIntOrNull()
                            if (p == null || p !in 1024..65535) {
                                error = "Port harus antara 1024 dan 65535"
                                ErrorBus.report(Src.SYSTEM, "Port harus antara 1024 dan 65535", force = true)
                            } else {
                                error = null
                                vm.save(p, token, domain, startupCommand, startupDirectory)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink),
                    ) {
                        AppIcon(Ic.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Simpan Setelan", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        } // end Host & tunnel group

        CollapsibleGroup(
            title = "Tampilan & umpan balik",
            subtitle = "Latar dan bacaan error",
            icon = Ic.Image,
            initiallyOpen = false,
        ) {
        BackgroundPanel(s, vm)

        Panel(compact = true) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .toggleable(value = s.readErrors, role = Role.Switch, onValueChange = { vm.setReadErrors(it) }),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                IconBadge(if (s.readErrors) Ic.Volume else Ic.VolumeOff, if (s.readErrors) Accent else Text3, size = 32.dp)
                Column(Modifier.weight(1f)) {
                    Text("Bacakan error", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Text1)
                    Text(
                        if (s.readErrors) "Error muncul di notifikasi dan dibacakan" else "Error muncul di notifikasi tanpa dibacakan",
                        fontSize = 12.sp,
                        color = Text2,
                    )
                }
                Switch(
                    checked = s.readErrors,
                    onCheckedChange = null,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Ink,
                        checkedTrackColor = Accent,
                        checkedBorderColor = Accent,
                        uncheckedThumbColor = Text2,
                        uncheckedTrackColor = Bg3,
                        uncheckedBorderColor = LineStrong,
                    ),
                )
            }
        }

        } // end Tampilan group

        CollapsibleGroup(
            title = "Pembayaran",
            subtitle = "Listener wallet dan notifikasi",
            icon = Ic.Zap,
            initiallyOpen = false,
        ) {
            PaymentListenerSettingsPanel(ctx)
        }

        CollapsibleGroup(
            title = "Akun & keamanan",
            subtitle = "Google login dan PIN",
            icon = Ic.Lock,
            initiallyOpen = false,
        ) {
            CloudAccountSettingsPanel(account)
            LockPanel(s, vm)
        }

        val version = remember(ctx) {
            runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull().orEmpty()
        }
        if (version.isNotBlank()) {
            Text(
                "Versi $version • Rilis ${ReleaseDate.format(version)}",
                fontSize = 12.sp,
                color = Text2,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

@Composable
private fun CloudAccountSettingsPanel(account: CloudAccountUiState) {
    Panel(compact = true) {
        SectionHead(Ic.Cloud, "Akun Google", "Kelola sesi akun", compact = true)
        Text(
            if (account.loggedIn) "Terhubung sebagai ${account.userName}" else "Belum ada akun Google yang terhubung",
            color = if (account.loggedIn) Success else Text2,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (account.loggedIn) {
            Button(
                onClick = { CloudSync.logout() },
                enabled = !account.busy,
                modifier = Modifier.fillMaxWidth().height(42.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3A1D24), contentColor = Color(0xFFFF8585)),
            ) {
                Text("Keluar dari akun", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

private data class InstalledWalletOption(
    val packageName: String,
    val label: String,
    val icon: ImageBitmap?,
)

@Composable
private fun PaymentListenerSettingsPanel(ctx: Context) {
    var listenerEnabled by remember { mutableStateOf(DanaPaymentListener.enabled(ctx)) }
    var popupEnabled by remember { mutableStateOf(PaymentListenerPrefs.popupEnabled(ctx)) }
    var speechEnabled by remember { mutableStateOf(PaymentListenerPrefs.speechEnabled(ctx)) }
    var selectedWallets by remember { mutableStateOf(PaymentListenerPrefs.selectedWallets(ctx)) }
    var skippedCount by remember { mutableStateOf(PaymentListenerPrefs.skippedNoLoginCount(ctx)) }
    var skippedAmount by remember { mutableStateOf(PaymentListenerPrefs.skippedLastAmount(ctx)) }
    val account by CloudSync.state.collectAsStateWithLifecycle()
    val installedWallets = remember(ctx) {
        PaymentListenerPrefs.knownWallets.mapNotNull { (packageName, fallbackLabel) ->
            val info = runCatching { ctx.packageManager.getApplicationInfo(packageName, 0) }.getOrNull()
                ?: return@mapNotNull null
            val label = runCatching { ctx.packageManager.getApplicationLabel(info).toString() }
                .getOrDefault(fallbackLabel).ifBlank { fallbackLabel }
            val icon = runCatching {
                ctx.packageManager.getApplicationIcon(info).toBitmap(96, 96).asImageBitmap()
            }.getOrNull()
            InstalledWalletOption(packageName, label, icon)
        }.sortedBy { it.label.lowercase() }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        listenerEnabled = DanaPaymentListener.enabled(ctx)
        skippedCount = PaymentListenerPrefs.skippedNoLoginCount(ctx)
        skippedAmount = PaymentListenerPrefs.skippedLastAmount(ctx)
    }

    Panel(compact = true) {
        SectionHead(Ic.Zap, "Listener pembayaran", "Pilih wallet yang dipantau", compact = true)
        Text(
            if (listenerEnabled) "Akses notifikasi aktif" else "Akses notifikasi belum aktif",
            color = if (listenerEnabled) Success else Warning,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
        )
        if (!account.loggedIn) {
            Text(
                "Login akun Google diperlukan agar nominal yang terdeteksi dikirim ke server. Tanpa login, deteksi hanya dicatat lokal.",
                fontSize = 12.sp,
                color = Warning,
            )
        }
        if (skippedCount > 0 && !account.loggedIn) {
            Text(
                "$skippedCount deteksi ditunda (terakhir Rp$skippedAmount). Login untuk mengirim ulang deteksi berikutnya.",
                fontSize = 12.sp,
                color = Warning,
            )
        }
        if (installedWallets.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                installedWallets.forEach { wallet ->
                    WalletChecklistRow(
                        wallet = wallet,
                        checked = wallet.packageName in selectedWallets,
                        onCheckedChange = { checked ->
                            selectedWallets = PaymentListenerPrefs.updateWalletSelection(ctx, wallet.packageName, checked)
                        },
                    )
                }
            }
            if (selectedWallets.isEmpty()) {
                Text("Tidak ada wallet yang dipantau.", fontSize = 12.sp, color = Warning)
            }
        } else {
                Text("Belum ada wallet yang didukung terpasang.", fontSize = 12.sp, color = Text2)
        }
        Button(
            onClick = { ctx.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) },
            modifier = Modifier.fillMaxWidth().height(40.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Bg3, contentColor = Text1),
        ) {
            Text(if (listenerEnabled) "Kelola akses notifikasi" else "Aktifkan akses notifikasi", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        Divider()
        ListenerToggleRow("Pop-up pembayaran", popupEnabled) {
            popupEnabled = it
            PaymentListenerPrefs.setPopupEnabled(ctx, it)
        }
        ListenerToggleRow("Bacakan ringkasan pembayaran", speechEnabled) {
            speechEnabled = it
            PaymentListenerPrefs.setSpeechEnabled(ctx, it)
        }
    }
}

@Composable
private fun WalletChecklistRow(
    wallet: InstalledWalletOption,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val shape = RoundedCornerShape(13.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (checked) Accent.copy(alpha = 0.08f) else Bg2.copy(alpha = 0.65f))
            .border(1.dp, if (checked) Accent.copy(alpha = 0.28f) else Line, shape)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange)
            .padding(horizontal = 9.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        Box(
            Modifier.size(34.dp).clip(RoundedCornerShape(9.dp)).background(Color.White),
            contentAlignment = Alignment.Center,
        ) {
            if (wallet.icon != null) {
                Image(wallet.icon, contentDescription = "Ikon ${wallet.label}", contentScale = ContentScale.Fit, modifier = Modifier.size(26.dp))
            } else {
                Text(wallet.label.take(1).uppercase(), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
        Text(wallet.label, modifier = Modifier.weight(1f), color = Text1, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        Checkbox(
            checked = checked,
            onCheckedChange = null,
            colors = CheckboxDefaults.colors(checkedColor = Accent, uncheckedColor = Text3, checkmarkColor = Ink),
        )
    }
}

@Composable
private fun ListenerToggleRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(title, modifier = Modifier.weight(1f), color = Text1, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Switch(checked = checked, onCheckedChange = null, colors = SwitchDefaults.colors(checkedThumbColor = Ink, checkedTrackColor = Accent))
    }
}

@Composable
private fun BrandingSettingsPanel(s: AppSettings, vm: MainViewModel) {
    var title by remember(s.brandTitle) { mutableStateOf(s.brandTitle) }
    var tagline by remember(s.brandTagline) { mutableStateOf(s.brandTagline) }
    var welcome by remember(s.welcomeText) { mutableStateOf(s.welcomeText) }
    var role by remember(s.roleLabel) { mutableStateOf(s.roleLabel) }
    var credit by remember(s.creditLine) { mutableStateOf(s.creditLine) }
    var live by remember(s.liveLabel) { mutableStateOf(s.liveLabel) }
    val dirty =
        title != s.brandTitle ||
            tagline != s.brandTagline ||
            welcome != s.welcomeText ||
            role != s.roleLabel ||
            credit != s.creditLine ||
            live != s.liveLabel

    Panel(compact = true) {
        SectionHead(Ic.PenLine, "Teks tampilan", "Muncul di Dashboard & Profil", compact = true)
        Field(value = title, onChange = { title = it.take(24) }, label = "Judul brand", icon = Ic.Hash, compact = true)
        Field(value = tagline, onChange = { tagline = it.take(48) }, label = "Tagline", icon = Ic.Terminal, compact = true)
        Field(value = welcome, onChange = { welcome = it.take(32) }, label = "Teks sambutan", icon = Ic.User, compact = true)
        Field(value = role, onChange = { role = it.take(16) }, label = "Label role", icon = Ic.Key, compact = true)
        Field(value = credit, onChange = { credit = it.take(64) }, label = "Bar kredit", icon = Ic.Link, compact = true)
        Field(value = live, onChange = { live = it.take(12) }, label = "Label LIVE", icon = Ic.Activity, compact = true)
        if (dirty) {
            Button(
                onClick = {
                    vm.setBranding(title, tagline, welcome, role, credit, live)
                },
                modifier = Modifier.fillMaxWidth().height(44.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink),
            ) {
                Text("Simpan teks tampilan", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
        Text(
            "Contoh: judul NIGHTSHADE, role DEVELOPER, kredit Developer By @nama",
            fontSize = 12.sp,
            color = Text3,
        )
    }
}
