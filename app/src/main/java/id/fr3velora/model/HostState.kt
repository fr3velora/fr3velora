package id.fr3velora

import kotlinx.coroutines.flow.MutableStateFlow

enum class TunnelStatus(val label: String) {
    STOPPED("Berhenti"),
    STARTING("Menyambung…"),
    CONNECTED("Terhubung"),
    RECONNECTING("Menyambung ulang…"),
    NO_BINARY("Binary cloudflared belum ada"),
    NO_TOKEN("Token belum diisi"),
}

object HostState {
    val serviceActive = MutableStateFlow(false)
    val tunnel = MutableStateFlow(TunnelStatus.STOPPED)

    val connectedSince = MutableStateFlow<Long?>(null)
}
