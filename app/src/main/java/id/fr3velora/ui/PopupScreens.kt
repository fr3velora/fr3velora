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
internal fun PopupBannerHeader(
    title: String,
    subtitle: String? = null,
    kicker: String = "FR3VELORA • SYSTEM",
    modifier: Modifier = Modifier,
) {
    Box(
        modifier.fillMaxWidth().aspectRatio(2.94f).clip(RoundedCornerShape(12.dp)),
    ) {
        Image(
            painter = painterResource(R.drawable.popup_banner_panel),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize(),
        )
        Column(
            Modifier.align(Alignment.CenterStart).fillMaxWidth(0.68f).padding(start = 12.dp, end = 2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                kicker.uppercase(), color = Color(0xFF8CF4FF), fontFamily = Mono,
                fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Text(
                title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                maxLines = 2, overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    subtitle, color = Color(0xFFD5F8FF), fontSize = 9.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Image(
            painter = painterResource(R.drawable.popup_mascot),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.align(Alignment.BottomEnd).height(90.dp).width(80.dp).padding(end = 2.dp),
        )
    }
}

@Composable
internal fun BoxScope.PopupFeedbackOverlay(message: PopupFeedbackMessage?, onDismiss: (Long) -> Unit) {
    Box(
        Modifier.align(Alignment.TopCenter).fillMaxWidth().statusBarsPadding()
            .padding(start = 16.dp, top = 8.dp, end = 16.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        AnimatedVisibility(
            visible = message != null,
            enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { -it / 3 },
            exit = fadeOut(tween(140)),
        ) {
            message?.let { current ->
                PopupBannerHeader(
                    title = current.text,
                    subtitle = if (current.isError) "Periksa pesan ini" else null,
                    kicker = if (current.isError) "FR3VELORA • ERROR" else "FR3VELORA • INFO",
                    modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()
                        .clickable(role = Role.Button, onClickLabel = "Tutup pesan", onClick = { onDismiss(current.id) }),
                )
            }
        }
    }
}

@Composable
internal fun WelcomePopup(onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.fillMaxWidth().widthIn(max = 460.dp)) {
                Box(
                    Modifier.fillMaxWidth().aspectRatio(2.94f)
                        .clip(RoundedCornerShape(18.dp)),
                ) {
                    Image(
                        painter = painterResource(R.drawable.popup_banner_panel),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Column(
                        Modifier.align(Alignment.CenterStart).fillMaxWidth(0.64f)
                            .padding(start = 18.dp, end = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Kicker("FR3VELORA • SYSTEM", color = Color(0xFF8CF4FF))
                        Text(
                            "Selamat datang!",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            "Terminal coding-mu siap digunakan.",
                            color = Color(0xFFD5F8FF),
                            fontSize = 13.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Image(
                    painter = painterResource(R.drawable.popup_mascot),
                    contentDescription = "Maskot Fr3velora",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.align(Alignment.BottomEnd)
                        .height(158.dp).width(140.dp).padding(end = 4.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            Box(
                Modifier.size(46.dp).clip(CircleShape)
                    .background(Bg2)
                    .border(1.dp, LineStrong, CircleShape)
                    .clickable(role = Role.Button, onClickLabel = "Tutup pop-up", onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) {
                AppIcon(Ic.Close, contentDescription = "Tutup pop-up", tint = Text1, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
internal fun StartupGate(error: String?, onRetry: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = TerminalBg, contentColor = Text1) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (error == null) {
                ProgressRing(null)
                Spacer(Modifier.height(16.dp))
                OverlayText("Memuat aplikasi…")
                Text("Menyiapkan Fr3velora", fontSize = 12.sp, color = Text3)
            } else {
                Banner(Ic.Alert, "Pengaturan belum dapat dibaca  $error", Danger)
                Spacer(Modifier.height(16.dp))
                GhostButton("Coba lagi", Ic.Reset, onRetry, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
