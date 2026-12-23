package id.fr3velora
import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.net.Uri
import android.widget.VideoView
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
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
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.cos
import kotlin.math.PI
import kotlin.math.sin

@Composable
internal fun ProfileScreen(vm: MainViewModel, onOpenSettings: () -> Unit) {
    val account by CloudSync.state.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { CloudSync.refreshProfile(context) }
    Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 4.dp, bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ProfileIdentityCard(
            account = account,
            settings = settings,
            onClick = { if (!account.loggedIn && !account.busy) CloudSync.beginLogin(context) },
            onOpenSettings = onOpenSettings,
        )
        if (!account.loggedIn) Button(
            onClick = { CloudSync.beginLogin(context) },
            enabled = !account.busy,
            modifier = Modifier.fillMaxWidth().height(48.dp).border(1.dp, Color(0xFF747775), RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = Color(0xFF1F1F1F),
                disabledContainerColor = Color(0xFFF1F3F4),
                disabledContentColor = Color(0xFF5F6368),
            ),
        ) {
            if (account.busy) LinearProgressIndicator(modifier = Modifier.width(28.dp), color = Color(0xFF4285F4)) else Image(
                painter = painterResource(R.drawable.ic_google_g),
                contentDescription = "Google",
                modifier = Modifier.size(19.dp),
            )
            Spacer(Modifier.width(10.dp)); Text(if (account.busy) "Menghubungkan…" else "Masuk dengan Google", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
        CloudAccountPanel()
    }
}

@Composable
internal fun ProfileIdentityCard(
    account: CloudAccountUiState,
    settings: AppSettings,
    onClick: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val tappable = !account.loggedIn && !account.busy
    val shape = RoundedCornerShape(22.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xFF151923), Color(0xFF0C1018), Bg1)))
            .border(1.dp, if (account.loggedIn) Success.copy(alpha = 0.42f) else LineStrong, shape)
            .clickable(enabled = tappable, role = Role.Button, onClickLabel = "Login dengan Google", onClick = onClick),
    ) {
        ServerProfileBanner(account, Modifier.matchParentSize())
        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(listOf(Color(0xC90A0D13), Color(0xA610141D), Color(0xD910141D))),
            ),
        )
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            Box(
                Modifier.size(92.dp).border(
                    2.dp,
                    Brush.sweepGradient(
                        listOf(
                            Color(0xFF4285F4),
                            Color(0xFF9B59E8),
                            Color(0xFFEA4335),
                            Color(0xFFFBBC05),
                            Color(0xFF34A853),
                            Color(0xFF4285F4),
                        ),
                    ),
                    CircleShape,
                ).padding(5.dp),
                contentAlignment = Alignment.Center,
            ) {
                AccountAvatar(account.profileUrl.takeIf { account.loggedIn }, Modifier.fillMaxSize())
                if (account.loggedIn) {
                    Box(
                        Modifier.align(Alignment.BottomEnd).size(16.dp).clip(CircleShape)
                            .background(if (account.offline) Warning else Color(0xFF22C55E))
                            .border(2.dp, Color(0xFF10141D), CircleShape),
                    )
                }
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (account.loggedIn) settings.welcomeText.ifBlank { "Selamat datang," } else settings.brandTitle.ifBlank { "FR3VELORA" },
                    color = Text2,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
                if (account.loggedIn) {
                    LiveStatusBadge(
                        label = settings.liveLabel.ifBlank { "LIVE" },
                        live = !account.offline,
                    )
                }
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = account.userName?.takeIf { it.isNotBlank() }
                        ?: if (account.busy) "Menghubungkan…"
                        else settings.brandTitle.ifBlank { "FR3VELORA" },
                    color = Text1,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (account.loggedIn && account.isAdmin) {
                    Spacer(Modifier.width(5.dp))
                    Image(
                        painter = painterResource(R.drawable.ic_verified_admin),
                        contentDescription = "Admin terverifikasi oleh server",
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (settings.roleLabel.isNotBlank()) {
                    RoleOutlineBadge(settings.roleLabel)
                }
                if (account.loggedIn) {
                    ProfileBadge("Google", Color(0xFF4285F4), google = true)
                    if (account.vipActive == true) ProfileBadge(account.vipPlan ?: "PLUS", Color(0xFF55D7C2), icon = ProfileSvg.Star)
                }
            }
            if (settings.creditLine.isNotBlank()) {
                CreditBar(settings.creditLine)
            }
            if (account.loggedIn && (account.email != null || account.accountCode != null)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    account.email?.let { ProfileInfoChip(ProfileSvg.Mail, it, Modifier.weight(1f)) }
                    account.accountCode?.let { ProfileInfoChip(ProfileSvg.Key, "ID: $it", Modifier.weight(1f)) }
                }
            } else if (!account.loggedIn) {
                Text("Masuk dengan Google untuk memuat profil server", color = Text2, fontSize = 12.sp, textAlign = TextAlign.Center)
            }
            if (account.loggedIn && (account.joinedAt != null || account.vipActive != null || account.vipExpiresAt != null || account.webhookEnabled != null)) {
                FlowRow(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    account.joinedAt?.let { ProfileInfoChip(ProfileSvg.Calendar, "Bergabung ${it.substringBefore('T')}") }
                    account.vipActive?.let {
                        ProfileInfoChip(ProfileSvg.Star, if (it) "VIP ${account.vipPlan ?: "Aktif"}" else "VIP nonaktif")
                    }
                    account.vipExpiresAt?.let { ProfileInfoChip(ProfileSvg.Calendar, "Sampai ${it.substringBefore('T')}") }
                    account.webhookEnabled?.let {
                        ProfileInfoChip(ProfileSvg.Link, "Webhook ${if (it) "aktif" else "nonaktif"}")
                    }
                }
            }
            if (account.loggedIn) {
                val statusColor = if (account.offline) Warning else if (account.vipActive == true) Color(0xFF70E0CD) else Success
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppIcon(
                        if (account.offline) ProfileSvg.Cloud else if (account.vipActive == true) ProfileSvg.Star else ProfileSvg.Check,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        when {
                            account.offline -> "Offline · menunggu koneksi"
                            account.vipActive == true -> "Anggota ${account.vipPlan ?: "PLUS"}"
                            else -> "Akun Google terhubung"
                        },
                        color = statusColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
        }
        Box(Modifier.align(Alignment.TopEnd).padding(top = 10.dp, end = 10.dp)) {
            ProfileSettingsButton(onOpenSettings)
        }
    }
}

@Composable
private fun ProfileBadge(label: String, tint: Color, icon: ImageVector? = null, google: Boolean = false) {
    Row(
        Modifier.clip(CircleShape).background(tint.copy(alpha = 0.13f))
            .border(1.dp, tint.copy(alpha = 0.35f), CircleShape)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when {
            google -> Image(painterResource(R.drawable.ic_google_g), contentDescription = null, modifier = Modifier.size(12.dp))
            icon != null -> AppIcon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(12.dp))
        }
        Text(label, color = Text1, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
private fun ProfileInfoChip(icon: ImageVector, value: String, modifier: Modifier = Modifier) {
    Row(
        modifier.clip(RoundedCornerShape(11.dp)).background(Color(0xFF1B202A))
            .border(1.dp, Line.copy(alpha = 0.75f), RoundedCornerShape(11.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(icon, contentDescription = null, tint = Text2, modifier = Modifier.size(14.dp))
        Text(value, color = Text1, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun CloudAccountPanel() {
    val account by CloudSync.state.collectAsStateWithLifecycle()
    Panel(glow = Accent) {
        SectionHead(ProfileSvg.CloudUpload, "Akun Google", "Status login dan sinkronisasi")
        Text(if (account.loggedIn) "Google · ${account.userName}" else "Akun Google belum terhubung", color = if (account.loggedIn) Success else Text2, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        SectionHead(ProfileSvg.CloudUpload, "Preferensi akun", "Disinkronkan otomatis")
        Text(
            when {
                !account.loggedIn -> "Masuk untuk memilih sumber preferensi."
                account.offline -> "Offline · sinkronisasi menunggu koneksi."
                account.syncing -> "Menyinkronkan preferensi…"
                else -> "Preferensi umum tersinkron otomatis."
            },
            color = if (account.offline) Warning else Text2,
            fontSize = 10.sp,
            lineHeight = 14.sp,
        )
        account.error?.let { Banner(ProfileSvg.Alert, it, Danger) }
        account.message?.let { Banner(ProfileSvg.Check, it, Accent) }
        Text(
            "Token, PIN/biometrik, perintah startup, folder, dan file tetap di perangkat.",
            fontSize = 10.sp,
            color = Text2,
            lineHeight = 14.sp,
        )
    }
}

@Composable
private fun ServerProfileBanner(account: CloudAccountUiState, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val url = account.profileBannerUrl
    val type = account.profileBannerType.orEmpty()
    val deviceKey = remember(url) { CloudSync.deviceKey(context) }
    val isVideo = type.startsWith("video/") && url != null && deviceKey != null
    var image by remember(url, type) { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
    LaunchedEffect(url, type, deviceKey) {
        image = withContext(Dispatchers.IO) {
            if (url == null || isVideo || deviceKey.isNullOrBlank()) null else runCatching {
                val connection = (java.net.URL(url).openConnection() as java.net.HttpURLConnection).apply {
                    connectTimeout = 10000
                    readTimeout = 15000
                    setRequestProperty("X-Device-Key", deviceKey)
                    setRequestProperty("Accept", "image/jpeg,image/png,image/*")
                    setRequestProperty("Cache-Control", "no-cache")
                }
                try {
                    if (connection.responseCode !in 200..299 || !connection.contentType.orEmpty().startsWith("image/") || connection.contentLengthLong > 20L * 1024 * 1024) return@runCatching null
                    connection.inputStream.use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
                } finally { connection.disconnect() }
            }.getOrNull()
        }
    }
    val sweep by rememberInfiniteTransition(label = "profileServerBanner").animateFloat(
        initialValue = -0.8f,
        targetValue = 1.8f,
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Restart),
        label = "profileBannerSweep",
    )
    Box(modifier.clip(RoundedCornerShape(22.dp))) {
        if (isVideo && url != null && !deviceKey.isNullOrBlank()) {
            val key = deviceKey
            val video = remember(url, key) {
                VideoView(context).apply {
                    setVideoURI(Uri.parse(url), mapOf("X-Device-Key" to key))
                    setOnPreparedListener { player: MediaPlayer ->
                        player.isLooping = true
                        player.setVolume(0f, 0f)
                        start()
                    }
                    setOnErrorListener { _, _, _ -> true }
                }
            }
            androidx.compose.runtime.DisposableEffect(video) {
                onDispose { video.stopPlayback() }
            }
            AndroidView(factory = { video }, modifier = Modifier.fillMaxSize())
        } else if (image != null) {
            Image(image, contentDescription = "Banner profil dari server", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            Image(
                painter = painterResource(R.drawable.profile_banner),
                contentDescription = "Latar profil animasi",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Canvas(Modifier.matchParentSize()) {
            val x = size.width * ((sweep + 0.8f) / 2.6f)
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, Color(0x2838DDF3), Color(0x20A855F7), Color.Transparent),
                    start = Offset(x - 100.dp.toPx(), 0f),
                    end = Offset(x + 100.dp.toPx(), size.height),
                ),
                size = size,
            )
        }
    }
}
