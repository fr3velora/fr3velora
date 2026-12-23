package id.fr3velora
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun FileRow(
    e: SiteEntry,
    selected: Boolean,
    selecting: Boolean,
    compact: Boolean,
    dimmed: Boolean,
    actions: List<RowAction>,
    onTap: () -> Unit,
    onLong: () -> Unit,
    onToggle: () -> Unit,
    onExtract: () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    var menu by remember { mutableStateOf(false) }
    val archive = !e.isDir && isArchiveName(e.name)
    val date = fmtDate(e.modified)
    val meta = (if (e.isDir) "${e.children} item" else humanSize(e.size)) + if (date.isEmpty()) "" else " · $date"
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = if (compact) 50.dp else 58.dp)
            .alpha(if (dimmed) 0.5f else 1f)
            .clip(shape)
            .background(if (selected) Accent.copy(alpha = 0.08f) else Bg1)
            .border(1.dp, if (selected) Accent.copy(alpha = 0.6f) else Line, shape)
            .combinedClickable(role = Role.Button, onClick = onTap, onLongClick = onLong)
            .padding(start = 9.dp, end = 5.dp, top = if (compact) 5.dp else 7.dp, bottom = if (compact) 5.dp else 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)).clickable(role = Role.Checkbox, onClickLabel = "Pilih", onClick = onToggle),
            contentAlignment = Alignment.Center,
        ) {
            when {
                selected || selecting -> CheckDot(selected)
                e.isDir -> FolderTypeIcon()
                else -> FileTypeIcon(e.name)
            }
        }
        Column(Modifier.weight(1f)) {
            Text(e.name, fontFamily = Mono, fontSize = if (compact) 11.sp else 12.sp, color = Text1, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(meta, fontFamily = Mono, fontSize = if (compact) 9.sp else 10.sp, color = Text3, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (archive && !selecting) {
            val pill = RoundedCornerShape(8.dp)
            Row(
                Modifier
                    .clip(pill)
                    .background(Accent.copy(alpha = 0.12f))
                    .border(1.dp, Accent.copy(alpha = 0.4f), pill)
                    .clickable(role = Role.Button, onClickLabel = "Ekstrak", onClick = onExtract)
                    .padding(horizontal = 9.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                AppIcon(Ic.Package, contentDescription = null, tint = Accent, modifier = Modifier.size(13.dp))
                Text("Ekstrak", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Accent)
            }
        }
        if (!selecting) {
            Box {
                Box(
                    Modifier.size(36.dp).clip(CircleShape).clickable(role = Role.Button, onClickLabel = "Menu", onClick = { menu = true }),
                    contentAlignment = Alignment.Center,
                ) {
                    AppIcon(Ic.More, contentDescription = "Menu", tint = Text2, modifier = Modifier.size(18.dp))
                }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, modifier = Modifier.background(Bg2)) {
                    actions.forEach { a ->
                        DropdownMenuItem(
                            text = { Text(a.label, fontSize = 13.sp) },
                            leadingIcon = { AppIcon(a.icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            colors = MenuDefaults.itemColors(
                                textColor = if (a.danger) Danger else Text1,
                                leadingIconColor = if (a.danger) Danger else Text2,
                            ),
                            onClick = { menu = false; a.run() },
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun EntryRow(
    leading: @Composable () -> Unit,
    name: String,
    meta: String,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 46.dp)
            .clip(shape)
            .background(Bg1)
            .border(1.dp, Line, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        leading()
        Text(name, modifier = Modifier.weight(1f), fontFamily = Mono, fontSize = 12.sp, color = Text1, maxLines = 1)
        Text(meta, fontFamily = Mono, fontSize = 11.sp, color = Text2, maxLines = 1)
    }
}

@Composable
internal fun MenuCard(icon: ImageVector, title: String, sub: String, enabled: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.5f)
            .clip(shape)
            .background(Bg1)
            .border(1.dp, LineStrong, shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        IconBadge(icon, Text2, size = 34.dp)
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Text1)
            Text(sub, fontSize = 11.sp, color = Text2, maxLines = 1)
        }
        AppIcon(Ic.ChevronRight, contentDescription = null, tint = Text3, modifier = Modifier.size(14.dp))
    }
}
