package id.fr3velora

import id.fr3velora.service.DanaPaymentListener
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.cos
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun Dashboard(vm: MainViewModel, onOpenSettings: () -> Unit = {}, onOpenTerminal: () -> Unit = {}, onOpenProfile: () -> Unit = {}) {
    val ctx = LocalContext.current
    val s by vm.settings.collectAsStateWithLifecycle()
    val active by HostState.serviceActive.collectAsStateWithLifecycle()
    val tun by HostState.tunnel.collectAsStateWithLifecycle()
    val since by HostState.connectedSince.collectAsStateWithLifecycle()
    val distro by Distro.state.collectAsStateWithLifecycle()
    val account by CloudSync.state.collectAsStateWithLifecycle()
    val listenerOn = remember { DanaPaymentListener.enabled(ctx) }
    val port = s.port

    var battOk by remember { mutableStateOf(isIgnoringBattery(ctx)) }
    var resumed by remember { mutableStateOf(true) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { battOk = isIgnoringBattery(ctx); resumed = true }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { resumed = false }

    var srv by remember { mutableStateOf(false) }
    LaunchedEffect(port, resumed) {
        if (!resumed) return@LaunchedEffect
        while (true) {
            srv = withContext(Dispatchers.IO) {
                try {
                    Socket().use { it.connect(InetSocketAddress("127.0.0.1", port), 400); true }
                } catch (_: Exception) {
                    false
                }
            }
            delay(3000)
        }
    }

    val tunColor = tunnelColor(tun)
    val serverColor = if (srv) Success else Text3

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Reveal(0) {
            HostHeaderCard(
                active = active,
                tunnelConnected = tun == TunnelStatus.CONNECTED,
                brandTitle = s.brandTitle,
                brandTagline = s.brandTagline,
                liveLabel = s.liveLabel,
            )
        }
        Reveal(0) {
            SetupReadyStrip(
                tokenReady = s.token.isNotBlank(),
                linuxReady = distro is DistroState.Ready,
                loggedIn = account.loggedIn,
                listenerOn = listenerOn,
                onOpenToken = onOpenSettings,
                onOpenLinux = onOpenTerminal,
                onOpenAccount = onOpenProfile,
                onOpenListener = onOpenSettings,
            )
        }
        Reveal(1) {
            Panel(glow = if (active) Accent else null) {
                SectionHead(Ic.Activity, "Pipeline host", "Host aktif → app di terminal → tunnel Cloudflare")

                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    PipeNode(Ic.Phone, "PERANGKAT", if (active) Success else Text3)
                    PipeWire(live = srv, color = serverColor, modifier = Modifier.weight(1f))
                    PipeNode(Ic.Server, "APLIKASI", serverColor)
                    PipeWire(live = tun == TunnelStatus.CONNECTED, color = tunColor, modifier = Modifier.weight(1f))
                    PipeNode(Ic.Cloud, "CLOUDFLARE", tunColor)
                }

                Divider()

                PortStatusBanner(port = port, serverRunning = srv, tint = serverColor)
            }
        }

        Reveal(2) {
            Panel {
                SectionHead(Ic.Globe, "Endpoint", "Lokal dan domain publik")
                LinkRow("Lokal", "http://localhost:$port")
                if (s.domain.isNotBlank()) {
                    Divider()
                    LinkRow("Publik", "https://${s.domain}")
                }
            }
        }

        Reveal(3) {
            ConnectButton(tun, active) {
                when {
                    active -> HostService.stop(ctx)
                    s.token.isBlank() ->
                        ErrorBus.report(Src.SYSTEM, "Token tunnel belum diisi. Isi dulu di Setelan.", force = true)
                    else -> HostService.start(ctx)
                }
            }
        }

        if (!battOk) {
            Panel(glow = Warning) {
                SectionHead(Ic.Battery, "Optimasi baterai aktif", "Tunnel bisa putus saat layar padam", Warning)
                Text(
                    "Beri pengecualian supaya tunnel tetap tersambung di background.",
                    fontSize = 12.sp,
                    color = Text2,
                )
                GhostButton(
                    text = "Izinkan jalan di background",
                    icon = Ic.Power,
                    onClick = { requestIgnoreBattery(ctx) },
                    modifier = Modifier.fillMaxWidth(),
                    tint = Warning,
                )
            }
        }
    }
}

@Composable
private fun HostHeaderCard(
    active: Boolean,
    tunnelConnected: Boolean,
    brandTitle: String,
    brandTagline: String,
    liveLabel: String,
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .height(108.dp)
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF102943), Color(0xFF111923), Bg1)))
            .border(1.dp, if (active) Accent.copy(alpha = 0.42f) else LineStrong, shape),
    ) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.horizontalGradient(listOf(Color(0xF5080B12), Color(0xC9080B12), Color(0x26080B12))),
            ),
        )
        Column(
            Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LiveStatusBadge(
                    label = liveLabel.ifBlank { "LIVE" },
                    live = tunnelConnected || active,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xD9080B12))
                        .border(1.dp, Accent.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(R.drawable.app_icon),
                        contentDescription = "Logo host",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    BrandTitleText(brandTitle.ifBlank { "FR3VELORA" }, size = 18.sp)
                    Text(
                        brandTagline.ifBlank { "Host · Tunnel · Terminal" },
                        color = Text2,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

internal fun tagColor(s: Src): Color = when (s) {
    Src.SERVER -> Success
    Src.TUNNEL -> Warning
    Src.SYSTEM -> Accent
}

internal fun styled(l: LogLine): AnnotatedString = buildAnnotatedString {
    withStyle(SpanStyle(color = Text3)) { append(l.time + " ") }
    withStyle(SpanStyle(color = tagColor(l.src), fontWeight = FontWeight.Bold)) { append(l.src.tag + " ") }
    withStyle(SpanStyle(color = if (l.isError) Danger else Text1)) { append(l.text) }
}

@Composable
internal fun FilterPill(label: String, selected: Boolean, icon: ImageVector? = null, onClick: () -> Unit) {
    Row(
        Modifier
            .clip(CircleShape)
            .background(if (selected) Accent.copy(alpha = 0.14f) else Bg2)
            .border(1.dp, if (selected) Accent.copy(alpha = 0.55f) else Line, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (icon != null) {
            AppIcon(icon, contentDescription = null, tint = if (selected) Accent else Text2, modifier = Modifier.size(13.dp))
        }
        Text(
            label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Accent else Text2,
        )
    }
}

@Composable
internal fun LogPane(modifier: Modifier = Modifier, translucent: Boolean = false, lead: (@Composable RowScope.() -> Unit)? = null) {
    val all by LogBus.lines.collectAsStateWithLifecycle()
    var filter by rememberSaveable { mutableIntStateOf(0) }
    var follow by rememberSaveable { mutableStateOf(true) }
    val shown = remember(all, filter) {
        when (filter) {
            1 -> all.filter { it.src == Src.TUNNEL }
            2 -> all.filter { it.src == Src.SYSTEM }
            else -> all
        }
    }
    val state = rememberLazyListState()
    val clipboard = LocalClipboardManager.current
    val ctx = LocalContext.current

    LaunchedEffect(shown.lastOrNull()?.id, follow) {
        if (follow && shown.isNotEmpty()) state.scrollToItem(shown.lastIndex)
    }

    Column(
        modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Semua", "Tunnel", "Sistem").forEachIndexed { i, label ->
                FilterPill(label, filter == i) { filter = i }
            }
            FilterPill("Ikuti", follow, Ic.ArrowDown) { follow = !follow }
        }

        val termShape = RoundedCornerShape(16.dp)
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(termShape)
                .background(if (translucent) TerminalBg.copy(alpha = 0.3f) else TerminalBg)
                .border(1.dp, LineStrong, termShape),
        ) {
            Row(
                Modifier.fillMaxWidth().background(if (translucent) Bg1.copy(alpha = 0.55f) else Bg1).padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (lead != null) {
                    lead()
                } else {
                    TermDot(Danger); Spacer(Modifier.width(6.dp))
                    TermDot(Warning); Spacer(Modifier.width(6.dp))
                    TermDot(Success); Spacer(Modifier.width(12.dp))
                    Text(
                        "fr3velora://log",
                        fontFamily = Mono,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = Text3,
                        modifier = Modifier.weight(1f),
                    )
                }
                Pill("${shown.size} BARIS", Accent)
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
            if (shown.isEmpty()) {
                Text(
                    "$ menunggu log",
                    modifier = Modifier.padding(14.dp),
                    fontFamily = Mono,
                    fontSize = 12.sp,
                    color = Success,
                )
            } else {
                LazyColumn(state = state, contentPadding = PaddingValues(12.dp)) {
                    items(shown, key = { it.id }) { l ->
                        Text(styled(l), fontFamily = Mono, fontSize = 12.sp, lineHeight = 18.sp)
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GhostButton(
                text = "Salin",
                icon = Ic.Copy,
                onClick = {
                    clipboard.setText(
                        AnnotatedString(shown.joinToString("\n") { "${it.time} [${it.src.tag}] ${it.text}" }),
                    )
                    PopupFeedbackBus.show("Log disalin")
                },
                modifier = Modifier.weight(1f),
            )
            GhostButton(
                text = "Bersihkan",
                icon = Ic.Trash,
                onClick = { LogBus.clear() },
                modifier = Modifier.weight(1f),
                tint = Danger,
            )
        }
    }
}

@Composable
internal fun TermDot(color: Color) {
    Box(Modifier.size(9.dp).clip(CircleShape).background(color))
}

@Composable
internal fun Field(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    placeholder: String = "",
    keyboard: KeyboardOptions = KeyboardOptions.Default,
    visual: VisualTransformation = VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null,
    compact: Boolean = false,
) {
    val ph: (@Composable () -> Unit)? = if (placeholder.isEmpty()) null else ({ Text(placeholder, fontSize = if (compact) 11.sp else 13.sp) })
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, fontSize = if (compact) 11.sp else 13.sp) },
        placeholder = ph,
        leadingIcon = { AppIcon(icon, contentDescription = null, modifier = Modifier.size(if (compact) 16.dp else 18.dp)) },
        trailingIcon = trailing,
        singleLine = true,
        keyboardOptions = keyboard,
        visualTransformation = visual,
        shape = RoundedCornerShape(12.dp),
        textStyle = TextStyle(fontFamily = Mono, fontSize = if (compact) 12.sp else 13.sp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Accent,
            unfocusedBorderColor = LineStrong,
            focusedLabelColor = Accent,
            unfocusedLabelColor = Text2,
            cursorColor = Accent,
            focusedContainerColor = Bg2,
            unfocusedContainerColor = Bg2,
            focusedLeadingIconColor = Accent,
            unfocusedLeadingIconColor = Text3,
            focusedTrailingIconColor = Accent,
            unfocusedTrailingIconColor = Text2,
            focusedTextColor = Text1,
            unfocusedTextColor = Text1,
            focusedPlaceholderColor = Text3,
            unfocusedPlaceholderColor = Text3,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
internal fun StepRow(no: Int, text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
        Box(
            Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(Accent.copy(alpha = 0.12f))
                .border(1.dp, Accent.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("0$no", fontFamily = Mono, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Accent)
        }
        Text(text, fontSize = 12.sp, color = Text2, lineHeight = 18.sp, modifier = Modifier.weight(1f))
    }
}
