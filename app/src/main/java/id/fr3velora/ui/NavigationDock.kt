package id.fr3velora
import android.graphics.BitmapFactory
import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin

@Composable
internal fun Dock(selected: Int, account: CloudAccountUiState, onSelect: (Int) -> Unit, modifier: Modifier) {
    val items = listOf(
        Ic.Dashboard to "Beranda",
        Ic.Folder to "File",
        Ic.Wifi to "Network",
        Ic.Terminal to "Terminal",
        Ic.User to "Profil",
    )
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Bg1.copy(alpha = if (LocalBgActive.current) 0.82f else 0.96f))
            .border(1.dp, LineStrong, shape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items.forEachIndexed { i, item ->
            val on = i == selected
            val iconLift by animateFloatAsState(
                targetValue = if (on) -3f else 0f,
                animationSpec = tween(220),
                label = "dockIconLift$i",
            )
            val iconScale by animateFloatAsState(
                targetValue = if (on) 1.12f else 1f,
                animationSpec = tween(220),
                label = "dockIconScale$i",
            )
            val glowAlpha by animateFloatAsState(
                targetValue = if (on) 1f else 0f,
                animationSpec = tween(260),
                label = "dockIconGlow$i",
            )
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (on) Accent.copy(alpha = 0.14f) else Color.Transparent)
                    .clickable(role = Role.Tab) { onSelect(i) }
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Box(Modifier.fillMaxWidth().height(7.dp), contentAlignment = Alignment.Center) {
                    Box(
                        Modifier
                            .size(width = 9.dp, height = 8.dp)
                            .graphicsLayer {
                                alpha = glowAlpha
                                translationY = (1f - glowAlpha) * 3.dp.toPx()
                            }
                            .background(
                                Brush.verticalGradient(listOf(Color.Transparent, Accent.copy(alpha = 0.22f))),
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            Modifier
                                .size(width = 2.dp, height = 7.dp)
                                .background(
                                    Brush.verticalGradient(listOf(Color.Transparent, Accent.copy(alpha = 0.95f))),
                                    CircleShape,
                                ),
                        )
                    }
                }
                Box(
                    Modifier
                        .size(width = 36.dp, height = 26.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (on) Accent.copy(alpha = 0.18f) else Color.Transparent),
                    contentAlignment = Alignment.Center,
                ) {
                    if (i == 4) {
                        AccountAvatar(
                            url = account.profileUrl.takeIf { account.loggedIn },
                            modifier = Modifier.size(21.dp).graphicsLayer {
                                translationY = iconLift.dp.toPx()
                                scaleX = iconScale
                                scaleY = iconScale
                            },
                        )
                    } else {
                        AnimatedDockVectorIcon(
                            imageVector = item.first,
                            selected = on,
                            lift = iconLift,
                            scale = iconScale,
                        )
                    }
                }
                Text(
                    item.second,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (on) Accent else Text2,
                )
            }
        }
    }
}

@Composable
internal fun AnimatedDockVectorIcon(imageVector: ImageVector, selected: Boolean, lift: Float, scale: Float) {
    val transition = rememberInfiniteTransition(label = "dockVector_${imageVector.name}")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200 + imageVector.name.length * 37, easing = LinearEasing)),
        label = "dockVectorPhase_${imageVector.name}",
    )
    val wave = sin(phase * (2.0 * PI)).toFloat()
    AppIcon(
        imageVector = imageVector,
        contentDescription = null,
        tint = if (selected) Accent else Text2,
        modifier = Modifier.size(30.dp).graphicsLayer {
            translationY = lift.dp.toPx() + wave * 1.1f.dp.toPx()
            rotationZ = 0f
            scaleX = scale
            scaleY = scale
            alpha = if (selected) 1f else 0.82f
        },
    )
}

@Composable
internal fun ProfileSettingsButton(onClick: () -> Unit) {
    val shape = RoundedCornerShape(11.dp)
    Box(
        Modifier.size(40.dp).clip(shape)
            .background(
                Brush.linearGradient(listOf(Color(0xFF303B4B), Color(0xFF111722), Color(0xFF273548))),
                shape,
            )
            .border(
                1.dp,
                Brush.linearGradient(listOf(Color(0xFF8A9BAD), Color(0xFF42DDF2), Color(0xFF58677A))),
                shape,
            )
            .clickable(role = Role.Button, onClickLabel = "Buka Setelan", onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        AppIcon(ProfileSvg.Settings, contentDescription = "Buka Setelan", tint = Text1, modifier = Modifier.size(19.dp))
    }
}

@Composable
internal fun AccountAvatar(url: String?, modifier: Modifier = Modifier) {
    var bitmap by remember(url) { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
    LaunchedEffect(url) {
        bitmap = withContext(Dispatchers.IO) {
            if (url.isNullOrBlank()) null else runCatching {
                val connection = (java.net.URL(url).openConnection() as java.net.HttpURLConnection).apply {
                    connectTimeout = 7000
                    readTimeout = 7000
                    instanceFollowRedirects = false
                }
                try {
                    if (connection.responseCode !in 200..299 || connection.contentLengthLong > 5L * 1024 * 1024) return@runCatching null
                    connection.inputStream.use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
                } finally { connection.disconnect() }
            }.getOrNull()
        }
    }
    Box(
        modifier.clip(CircleShape).background(Bg3).border(1.dp, LineStrong, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        val currentBitmap = bitmap
        if (currentBitmap != null) Image(currentBitmap, contentDescription = "Foto profil akun", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        else AppIcon(ProfileSvg.User, contentDescription = "Profil", tint = Accent, modifier = Modifier.size(14.dp))
    }
}
