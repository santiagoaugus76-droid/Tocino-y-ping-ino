package com.example.game

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket

const val LAN_PORT = 48765

enum class LanRole {
    NONE,
    HOST,
    CLIENT
}

data class RemotePlayerState(
    val name: String = "Amigo",
    val hero: HeroKind = HeroKind.PINGUINO,
    val costume: CostumeKind = CostumeKind.CLASSIC,
    val x: Float = 655f,
    val y: Float = GROUND_Y,
    val facing: Float = 1f,
    val ducking: Boolean = false,
    val onGround: Boolean = true,
    val shooting: Boolean = false,
    val shieldActive: Boolean = false,
    val animTime: Float = 0f,
    val inWorld: Boolean = true
)

data class LanSessionState(
    val role: LanRole = LanRole.NONE,
    val connected: Boolean = false,
    val localIp: String = "",
    val statusText: String = "Sin conexión Wi-Fi",
    val errorText: String? = null,
    val remotePlayer: RemotePlayerState? = null
)

/**
 * Real peer-to-peer Wi-Fi LAN multiplayer manager using TCP sockets on port 48765.
 * Zero mock servers, zero Firebase required — connects two real devices on the same Wi-Fi!
 */
class LanMultiplayerManager(
    private val onRemoteStartLevel: (LevelId) -> Unit,
    private val onRemoteReturnWorld: () -> Unit
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var job: Job? = null
    private var serverSocket: ServerSocket? = null
    private var socket: Socket? = null
    @Volatile
    private var writer: BufferedWriter? = null
    private var lastSendMs = 0L

    private val _state = MutableStateFlow(LanSessionState(localIp = getLocalIpv4()))
    val state: StateFlow<LanSessionState> = _state.asStateFlow()

    fun refreshLocalIp() {
        _state.update { it.copy(localIp = getLocalIpv4()) }
    }

    fun hostRoom() {
        disconnect()
        val ip = getLocalIpv4()
        _state.value = LanSessionState(
            role = LanRole.HOST,
            connected = false,
            localIp = ip,
            statusText = "Esperando jugador en $ip:$LAN_PORT...",
            errorText = null
        )
        job = scope.launch {
            try {
                val srv = ServerSocket()
                srv.reuseAddress = true
                srv.bind(InetSocketAddress(LAN_PORT))
                serverSocket = srv
                val client = srv.accept()
                client.tcpNoDelay = true
                socket = client
                writer = BufferedWriter(OutputStreamWriter(client.getOutputStream(), Charsets.UTF_8))
                _state.update {
                    it.copy(
                        connected = true,
                        statusText = "¡Jugador conectado!",
                        errorText = null
                    )
                }
                readLoop(client)
            } catch (e: Exception) {
                if (isActive) {
                    _state.update {
                        it.copy(
                            connected = false,
                            statusText = "Sala cerrada",
                            errorText = e.message?.take(60) ?: "No se pudo abrir la sala"
                        )
                    }
                }
            } finally {
                closeSockets()
            }
        }
    }

    fun joinRoom(hostIpRaw: String) {
        val hostIp = hostIpRaw.trim()
        if (hostIp.isEmpty()) {
            _state.update { it.copy(errorText = "Escribe la IP del anfitrión") }
            return
        }
        disconnect()
        _state.value = LanSessionState(
            role = LanRole.CLIENT,
            connected = false,
            localIp = getLocalIpv4(),
            statusText = "Conectando a $hostIp:$LAN_PORT...",
            errorText = null
        )
        job = scope.launch {
            try {
                val client = Socket()
                client.connect(InetSocketAddress(hostIp, LAN_PORT), 4500)
                client.tcpNoDelay = true
                socket = client
                writer = BufferedWriter(OutputStreamWriter(client.getOutputStream(), Charsets.UTF_8))
                _state.update {
                    it.copy(
                        connected = true,
                        statusText = "¡Conectado a $hostIp!",
                        errorText = null
                    )
                }
                readLoop(client)
            } catch (e: Exception) {
                if (isActive) {
                    _state.update {
                        it.copy(
                            role = LanRole.NONE,
                            connected = false,
                            statusText = "No se pudo conectar",
                            errorText = "Verifica la IP y que ambos usen el mismo Wi-Fi"
                        )
                    }
                }
            } finally {
                closeSockets()
            }
        }
    }

    fun sendPlayerState(player: RemotePlayerState) {
        if (!_state.value.connected) return
        val now = System.currentTimeMillis()
        if (now - lastSendMs < 40L) return // ~25 Hz real-time sync
        lastSendMs = now
        val safeName = player.name.replace("|", " ").replace("\n", " ").take(18).ifBlank { "Amigo" }
        val line = "STATE|$safeName|${player.hero.name}|${player.costume.name}|" +
            "${player.x}|${player.y}|${player.facing}|${player.ducking}|${player.onGround}|" +
            "${player.shooting}|${player.shieldActive}|${player.animTime}|${player.inWorld}"
        sendLine(line)
    }

    fun sendStartLevel(level: LevelId) {
        if (!_state.value.connected) return
        sendLine("START|${level.name}")
    }

    fun sendReturnWorld() {
        if (!_state.value.connected) return
        sendLine("WORLD")
    }

    private fun sendLine(line: String) {
        scope.launch {
            try {
                val w = writer ?: return@launch
                synchronized(w) {
                    w.write(line)
                    w.newLine()
                    w.flush()
                }
            } catch (_: Exception) {
                // Socket readLoop handles disconnect cleanly
            }
        }
    }

    private fun readLoop(client: Socket) {
        val reader = BufferedReader(InputStreamReader(client.getInputStream(), Charsets.UTF_8))
        while (scope.isActive && !client.isClosed) {
            val line = reader.readLine() ?: break
            val parts = line.split("|")
            when (parts.firstOrNull()) {
                "STATE" -> if (parts.size >= 13) {
                    val hero = runCatching { HeroKind.valueOf(parts[2]) }.getOrDefault(HeroKind.PINGUINO)
                    val costume = runCatching { CostumeKind.valueOf(parts[3]) }.getOrDefault(CostumeKind.CLASSIC)
                    val remote = RemotePlayerState(
                        name = parts[1].ifBlank { "Amigo" },
                        hero = hero,
                        costume = costume,
                        x = parts[4].toFloatOrNull() ?: 655f,
                        y = parts[5].toFloatOrNull() ?: GROUND_Y,
                        facing = parts[6].toFloatOrNull() ?: 1f,
                        ducking = parts[7].toBooleanStrictOrNull() ?: false,
                        onGround = parts[8].toBooleanStrictOrNull() ?: true,
                        shooting = parts[9].toBooleanStrictOrNull() ?: false,
                        shieldActive = parts[10].toBooleanStrictOrNull() ?: false,
                        animTime = parts[11].toFloatOrNull() ?: 0f,
                        inWorld = parts[12].toBooleanStrictOrNull() ?: true
                    )
                    _state.update { it.copy(remotePlayer = remote, connected = true) }
                }
                "START" -> if (parts.size >= 2) {
                    val lvl = runCatching { LevelId.valueOf(parts[1]) }.getOrNull()
                    if (lvl != null) onRemoteStartLevel(lvl)
                }
                "WORLD" -> onRemoteReturnWorld()
            }
        }
        _state.update {
            it.copy(
                connected = false,
                remotePlayer = null,
                statusText = "Otro jugador se desconectó"
            )
        }
    }

    fun disconnect() {
        job?.cancel()
        job = null
        closeSockets()
        _state.value = LanSessionState(
            role = LanRole.NONE,
            connected = false,
            localIp = getLocalIpv4(),
            statusText = "Sin conexión Wi-Fi",
            errorText = null,
            remotePlayer = null
        )
    }

    private fun closeSockets() {
        runCatching { writer?.close() }
        writer = null
        runCatching { socket?.close() }
        socket = null
        runCatching { serverSocket?.close() }
        serverSocket = null
    }

    fun release() {
        disconnect()
        scope.cancel()
    }

    private fun getLocalIpv4(): String {
        return runCatching {
            val interfaces = NetworkInterface.getNetworkInterfaces() ?: return@runCatching "127.0.0.1"
            for (intf in interfaces) {
                if (!intf.isUp || intf.isLoopback) continue
                for (addr in intf.inetAddresses) {
                    if (addr is Inet4Address && !addr.isLoopbackAddress) {
                        return@runCatching addr.hostAddress ?: "127.0.0.1"
                    }
                }
            }
            "127.0.0.1"
        }.getOrDefault("127.0.0.1")
    }
}
