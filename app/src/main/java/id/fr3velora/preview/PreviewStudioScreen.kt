package id.fr3velora

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import java.nio.ByteBuffer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val MAX_EDIT_BYTES = 200 * 1024

private class StudioEntry(val doc: DocumentFile, val name: String, val isDir: Boolean)
private class StudioDoc(val uri: Uri, val name: String)

@Composable
internal fun PreviewStudioScreen(vm: MainViewModel, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val app = ctx.applicationContext
    val scope = rememberCoroutineScope()
    val prefs = remember { app.getSharedPreferences("studio", Context.MODE_PRIVATE) }
    val host = remember(vm) { PluginHost(vm) }

    var tree by remember { mutableStateOf(prefs.getString("tree", null)) }
    var dirs by remember { mutableStateOf(listOf<DocumentFile>()) }
    var files by remember { mutableStateOf(listOf<StudioEntry>()) }
    var open by remember { mutableStateOf<StudioDoc?>(null) }
    var text by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf("") }
    var preview by remember { mutableStateOf(false) }
    var plugin by remember { mutableStateOf<PluginEntry?>(null) }
    var generation by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    // Semua operasi file lewat sini supaya error tampil, tidak membuat app crash.
    fun task(block: suspend () -> Unit) {
        if (busy) return
        busy = true
        scope.launch {
            error = null
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                error = "${e.javaClass.simpleName}: ${e.message.orEmpty()}"
                DiagnosticsLog.error("Fr3veloraStudio", "Operasi Studio gagal", e)
            } finally {
                busy = false
            }
        }
    }

    fun write(doc: StudioDoc, content: String) {
        val out = app.contentResolver.openOutputStream(doc.uri, "wt") ?: error("File tidak bisa ditulis.")
        out.use { it.write(content.toByteArray()) }
    }

    fun builtDex(): DocumentFile? {
        var doc = DocumentFile.fromTreeUri(app, Uri.parse(tree ?: return null))
        for (part in listOf("plugin", "build", "plugin", "plugin.dex")) doc = doc?.findFile(part)
        return doc
    }

    // Kode berubah: dex lama dibuang supaya tampilan lama tidak pernah muncul lagi.
    // File unduhan milik pengguna tidak dihapus, hanya dilupakan.
    fun discardOldDex() {
        plugin = null
        preview = false
        prefs.edit().remove("dex").apply()
        val old = builtDex() ?: return
        check(old.delete()) { "plugin.dex lama tidak bisa dihapus." }
    }

    suspend fun saveNow() {
        val doc = open ?: return
        val content = text
        if (content == saved) return
        withContext(Dispatchers.IO) { write(doc, content) }
        saved = content
        withContext(Dispatchers.IO) { discardOldDex() }
    }

    suspend fun showPlugin(uri: Uri) {
        plugin = withContext(Dispatchers.IO) { PluginLoader.load(app, uri) }
        prefs.edit().putString("dex", uri.toString()).apply()
        generation++
        preview = true
    }

    val dexPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) task { showPlugin(uri) }
    }
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) task {
            app.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
            )
            prefs.edit().putString("tree", uri.toString()).remove("dex").apply()
            dirs = emptyList()
            open = null
            plugin = null
            tree = uri.toString()
        }
    }

    fun pickDex() {
        AppLock.suspendOnce()
        dexPicker.launch(arrayOf("*/*"))
    }

    fun openPreview() = task {
        saveNow()
        // Selalu baca ulang dari file, jangan pakai tampilan yang sudah dimuat.
        plugin = null
        preview = false
        val built = withContext(Dispatchers.IO) { builtDex()?.uri }
        val uri = built ?: prefs.getString("dex", null)?.let { Uri.parse(it) }
        if (uri != null) {
            showPlugin(uri)
        } else {
            error = "Belum ada build baru. Build dulu, lalu pilih plugin.dex yang baru."
            pickDex()
        }
    }

    fun openFile(entry: StudioEntry) = task {
        val content = withContext(Dispatchers.IO) {
            require(entry.doc.length() <= MAX_EDIT_BYTES) { "File terlalu besar untuk diedit (maks 200 KB)." }
            val input = app.contentResolver.openInputStream(entry.doc.uri) ?: error("File tidak bisa dibuka.")
            val bytes = input.use { it.readBytes() }
            require(bytes.none { it == 0.toByte() }) { "Ini file biner, tidak bisa diedit." }
            // Decoder ketat: file non UTF-8 ditolak supaya tidak rusak saat disimpan.
            Charsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString()
        }
        text = content
        saved = content
        open = StudioDoc(entry.doc.uri, entry.name)
    }

    fun back() {
        when {
            preview -> preview = false
            open != null -> task {
                saveNow()
                open = null
            }
            dirs.isNotEmpty() -> dirs = dirs.dropLast(1)
            else -> onClose()
        }
    }
    BackHandler { back() }

    // Rotasi atau pindah aplikasi: simpan dulu supaya editan tidak hilang.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        val doc = open
        if (doc != null && text != saved) {
            runCatching { write(doc, text) }
                .mapCatching {
                    saved = text
                    discardOldDex()
                }
                .onFailure { error = "Gagal menyimpan: ${it.message.orEmpty()}" }
        }
    }

    LaunchedEffect(tree, dirs) {
        files = emptyList()
        val root = tree ?: return@LaunchedEffect
        try {
            files = withContext(Dispatchers.IO) {
                val dir = dirs.lastOrNull() ?: DocumentFile.fromTreeUri(app, Uri.parse(root))
                dir?.listFiles().orEmpty()
                    .map { StudioEntry(it, it.name.orEmpty(), it.isDirectory) }
                    .sortedWith(compareBy<StudioEntry> { !it.isDir }.thenBy { it.name.lowercase() })
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = "Folder tidak bisa dibaca. Pilih ulang foldernya."
        }
    }

    Column(Modifier.fillMaxSize().imePadding()) {
        // Bar atas: kembali di kiri, Preview di pojok kanan.
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SmallAction(Ic.ArrowLeft, "Kembali") { back() }
            Text(
                when {
                    preview -> "Preview"
                    else -> open?.let { it.name + if (text != saved) " *" else "" }
                        ?: dirs.lastOrNull()?.name ?: "Studio APK"
                },
                color = Text1,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (preview) {
                SmallAction(Ic.Folder, "Pilih plugin.dex") { pickDex() }
                SmallAction(Ic.Code, "Kembali ke kode") { preview = false }
            } else {
                if (open != null) {
                    SmallAction(Ic.Save, "Simpan") { task { saveNow() } }
                } else {
                    SmallAction(Ic.Folder, "Buka folder proyek") {
                        AppLock.suspendOnce()
                        folderPicker.launch(null)
                    }
                }
                SmallAction(Ic.Play, "Preview") { openPreview() }
            }
        }
        if (busy) Text("Memproses…", color = Text2, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 16.dp))
        error?.let { Text(it, color = Danger, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 16.dp)) }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            val loaded = plugin
            when {
                preview && loaded != null -> key(generation) { loaded.Content(host) }
                open != null -> BasicTextField(
                    value = text,
                    onValueChange = { text = it },
                    enabled = !busy,
                    textStyle = TextStyle(color = Text1, fontFamily = Mono, fontSize = 12.sp, lineHeight = 18.sp),
                    cursorBrush = SolidColor(Accent),
                    modifier = Modifier.fillMaxSize().background(TerminalBg).padding(12.dp),
                )
                tree == null -> Text(
                    "Tekan ikon folder di atas, lalu pilih folder proyek (yang berisi app/ dan plugin/).",
                    color = Text2,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(16.dp),
                )
                else -> LazyColumn(Modifier.fillMaxSize()) {
                    items(files, key = { it.doc.uri.toString() }) { item ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (item.isDir) dirs = dirs + item.doc else openFile(item)
                                    Unit
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            AppIcon(if (item.isDir) Ic.Folder else Ic.File, null, tint = if (item.isDir) Accent else Text2)
                            Text(item.name, color = Text1, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}
