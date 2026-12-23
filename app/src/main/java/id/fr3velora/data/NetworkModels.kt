package id.fr3velora

import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.display.DisplayManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.TrafficStats
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.Inet4Address
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.roundToInt

data class ConnInfo(
    val online: Boolean = false,
    val type: String = "Tidak ada koneksi",
    val localIp: String = "—",
    val dns: String = "—",
    val linkMbps: Int = -1,
    val signalDbm: Int = 0,
    val bandLabel: String = "—",
    val downKbps: Int = 0,
    val upKbps: Int = 0,
    val metered: Boolean = false,
)

data class DeviceInfo(
    val name: String = "—",
    val android: String = "—",
    val hardware: String = "—",
    val abi: String = "—",
    val cores: Int = 0,
    val ramTotal: Long = 0,
    val ramFree: Long = 0,
    val storTotal: Long = 0,
    val storFree: Long = 0,
    val battPct: Int = -1,
    val battTemp: Float = 0f,
    val charging: Boolean = false,
    val screen: String = "—",
    val refresh: Int = 0,
    val uptime: String = "—",
)

enum class Phase(val label: String) {
    IDLE("SIAP"),
    PING("MENGUKUR PING"),
    DOWN("UNDUH"),
    UP("UNGGAH"),
    DONE("SELESAI"),
    ERROR("GAGAL"),
}

data class SpeedState(
    val phase: Phase = Phase.IDLE,
    val live: Float = 0f,
    val pingMs: Int = -1,
    val jitterMs: Int = -1,
    val downMbps: Float = -1f,
    val upMbps: Float = -1f,
    val ip: String = "",
    val isp: String = "",
    val city: String = "",
    val error: String? = null,
)
