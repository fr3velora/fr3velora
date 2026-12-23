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
fun Fr3veloraTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, typography = AppTypography, content = content)
}

@Composable
internal fun AppIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Text1,
) {
    val transition = rememberInfiniteTransition(label = "appIcon_${imageVector.name}")
    val motion by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1750 + imageVector.name.length * 31), RepeatMode.Reverse),
        label = "appIconMotion_${imageVector.name}",
    )
    MaterialIcon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.graphicsLayer {
            rotationZ = motion * 1.2f
            translationY = motion * 0.35f.dp.toPx()
            scaleX = 1f + motion * 0.008f
            scaleY = 1f - motion * 0.008f
        },
    )
}

@Composable
fun App(
    onRetryStartup: () -> Unit = {},
    initialTab: Int = 0,
    recoveryRequest: Int = 0,
    homeRequest: Int = 0,
) {
    val account by CloudSync.state.collectAsStateWithLifecycle()
    val errorPopup by ErrorBus.popupError.collectAsStateWithLifecycle()
    val startupReady by AppLock.ready.collectAsStateWithLifecycle()
    val startupError by AppLock.initializationError.collectAsStateWithLifecycle()
    if (!startupReady) {
        Box(Modifier.fillMaxSize()) {
            StartupGate(startupError, onRetryStartup)
            errorPopup?.let { error -> ErrorFloatingDialog(error) { ErrorBus.dismissPopup(error.id) } }
        }
        return
    }
    val ctx = LocalContext.current
    val vm: MainViewModel = viewModel()
    var tab by rememberSaveable { mutableIntStateOf(initialTab) }
    var settingsPage by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(recoveryRequest) {
        if (recoveryRequest > 0) {
            tab = 3
            settingsPage = false
        }
    }
    LaunchedEffect(homeRequest) {
        if (homeRequest > 0) {
            tab = 0
            settingsPage = false
        }
    }
    var notificationPostedThisSession by rememberSaveable { mutableStateOf(false) }
    var notificationRetryTick by remember { mutableIntStateOf(0) }
    var showWelcomePopup by rememberSaveable { mutableStateOf(true) }
    var popupFeedback by remember { mutableStateOf<PopupFeedbackMessage?>(null) }
    var notificationPermissionGranted by remember(ctx) {
        mutableStateOf(PopupNotification.isAllowed(ctx))
    }
    val settings by vm.settings.collectAsStateWithLifecycle()
    val locked by AppLock.locked.collectAsStateWithLifecycle()

    val notifPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notificationPermissionGranted = granted && PopupNotification.isAllowed(ctx)
        ErrorBus.retryPendingNotifications()
        NetworkConnectionNotifier.retryIfOffline()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        notificationPermissionGranted = PopupNotification.isAllowed(ctx)
        NetworkConnectionNotifier.retryIfOffline()
        notificationRetryTick++
    }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    LaunchedEffect(notificationPermissionGranted, locked, tab, settingsPage, notificationRetryTick) {
        if (notificationPermissionGranted && !locked && tab == 0 && !settingsPage &&
            !notificationPostedThisSession
        ) {
            for (waitMs in listOf(0L, 1800L, 6000L)) {
                if (waitMs > 0) delay(waitMs)
                if (!notificationPermissionGranted || locked || tab != 0 || settingsPage) break
                if (PopupNotification.showWelcome(ctx)) {
                    notificationPostedThisSession = true
                    break
                }
            }
        }
    }
    LaunchedEffect(Unit) {
        PopupFeedbackBus.events.collect { message ->
            popupFeedback = message
            launch {
                delay(if (message.isError) 4200L else 2600L)
                if (popupFeedback?.id == message.id) popupFeedback = null
            }
        }
    }

    Surface(color = Color.Transparent, contentColor = Text1) {
        AppBackground(settings) {
            if (locked) {
                LockScreen(vm)
                return@AppBackground
            }
            val imeOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0
            Box(
                Modifier
                    .fillMaxSize()
                    .then(if (tab == 3) Modifier else Modifier.statusBarsPadding())
                    .then(if (imeOpen) Modifier else Modifier.navigationBarsPadding()),
            ) {

                AnimatedContent(
                    targetState = when { settingsPage -> -2; tab == 4 -> -3; else -> tab },
                    transitionSpec = {

                        if (targetState == 3) {
                            fadeIn(tween(200)) togetherWith ExitTransition.None
                        } else {
                            (fadeIn(tween(240)) + slideInVertically(tween(280)) { it / 28 }) togetherWith ExitTransition.None
                        }
                    },
                    modifier = Modifier
                    .fillMaxSize()
                        .padding(top = if (tab == 0 || tab == 2 || tab == 3 || tab == 4) 0.dp else 24.dp)
                        .padding(bottom = if (imeOpen) 0.dp else when (tab) { 2 -> 84.dp; 3 -> 74.dp; else -> 64.dp }),
                    label = "tab",
                ) { t ->
                    when (t) {
                        -2 -> SettingsScreen(vm)
                        -3 -> ProfileScreen(vm) { settingsPage = true }
                        0 -> Dashboard(vm, onOpenSettings = { settingsPage = true }, onOpenTerminal = { tab = 3 }, onOpenProfile = { tab = 4 })
                        1 -> SiteScreen(vm)
                        2 -> NetworkScreen()
                        3 -> Terminal()
                    }
                }
            }
            BackHandler(enabled = settingsPage) {
                settingsPage = false
            }
            if (!imeOpen) {
                Dock(
                    selected = if (settingsPage) -1 else tab,
                    account = account,
                    onSelect = { tab = it; settingsPage = false },
                modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }
            if (showWelcomePopup && !imeOpen && !settingsPage && tab == 0) {
                WelcomePopup { showWelcomePopup = false }
            }
            PopupFeedbackOverlay(popupFeedback) { id ->
                if (popupFeedback?.id == id) popupFeedback = null
            }
            errorPopup?.let { error ->
                ErrorFloatingDialog(error) { ErrorBus.dismissPopup(error.id) }
            }
            if (account.syncChoiceRequired) {
                AccountSyncChoiceDialog(
                    account = account,
                    onUseAccount = { CloudSync.resolveSyncChoice(ctx, true) },
                    onKeepDevice = { CloudSync.resolveSyncChoice(ctx, false) },
                )
            }
        }
    }
}


@Composable
private fun AccountSyncChoiceDialog(
    account: CloudAccountUiState,
    onUseAccount: () -> Unit,
    onKeepDevice: () -> Unit,
) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp).widthIn(max = 390.dp),
            shape = RoundedCornerShape(20.dp),
            color = Bg1,
            border = BorderStroke(1.dp, LineStrong),
        ) {
            Column(
                Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Text("Pilih sumber preferensi", color = Text1, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Login berhasil. Gunakan pengaturan umum yang tersimpan di akun, atau pertahankan pengaturan perangkat ini.",
                    color = Text2,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                )
                Text(
                    "Tersinkron: port, domain, mulai otomatis, bacakan error, dan mode/redup latar.",
                    color = Text2,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                )
                Text(
                    "Token, PIN/biometrik, perintah startup, folder, dan file tetap lokal. Media latar khusus tidak ikut disalin.",
                    color = Text2,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                )
                account.error?.let { Text(it, color = Danger, fontSize = 10.sp, lineHeight = 14.sp) }
                if (account.syncing) LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = Accent)
                Button(
                    onClick = onUseAccount,
                    enabled = !account.syncing,
                    modifier = Modifier.fillMaxWidth().height(42.dp),
                    shape = RoundedCornerShape(11.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink),
                ) { Text(if (account.syncing) "Memproses…" else "Gunakan data akun", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                Button(
                    onClick = onKeepDevice,
                    enabled = !account.syncing,
                    modifier = Modifier.fillMaxWidth().height(42.dp),
                    shape = RoundedCornerShape(11.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Bg3, contentColor = Text1),
                ) { Text("Tetap gunakan data perangkat", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
            }
        }
    }
}
