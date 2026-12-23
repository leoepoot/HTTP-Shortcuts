package ch.rmy.android.http_shortcuts.activities.remote_edit

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.nio.charset.StandardCharsets

data class DiscoveredEditor(
    val id: String,
    val name: String,
    val baseUrl: String,
)

object RemoteEditDiscovery {

    private const val PORT = 18800
    private const val PROTOCOL = "hse-editor-discovery"
    private const val MAX_VERSION = 1
    private const val BUFFER_SIZE = 2048
    private const val DISCOVERY_TIMEOUT_MS = 6000

    suspend fun discover(): List<DiscoveredEditor> = withContext(Dispatchers.IO) {
        val socket = try {
            DatagramSocket(PORT)
        } catch (e: Exception) {
            return@withContext emptyList()
        }
        try {
            socket.soTimeout = DISCOVERY_TIMEOUT_MS
            val buffer = ByteArray(BUFFER_SIZE)
            val packet = DatagramPacket(buffer, buffer.size)
            socket.receive(packet)
            parsePacket(packet)
        } catch (e: Exception) {
            emptyList()
        } finally {
            socket.close()
        }
    }

    private fun parsePacket(packet: DatagramPacket): List<DiscoveredEditor> {
        val payload = String(packet.data, 0, packet.length, StandardCharsets.UTF_8)
        val host = packet.address?.hostAddress ?: return emptyList()
        val json = try {
            JSONObject(payload)
        } catch (e: Exception) {
            return emptyList()
        }
        if (json.optString("protocol") != PROTOCOL) return emptyList()
        val version = json.optInt("version", -1)
        if (version > MAX_VERSION || version < 1) return emptyList()
        val instances: JSONArray = json.optJSONArray("instances") ?: return emptyList()
        val seenIds = HashSet<String>()
        val result = ArrayList<DiscoveredEditor>()
        for (i in 0 until instances.length()) {
            val inst = instances.optJSONObject(i) ?: continue
            val id = inst.optString("id").takeUnless { it.isEmpty() } ?: continue
            if (!seenIds.add(id)) continue
            val name = inst.optString("name").takeUnless { it.isEmpty() } ?: continue
            val port = inst.optInt("port", -1)
            if (port <= 0) continue
            val path = inst.optString("path").takeUnless { it.isEmpty() } ?: continue
            val scheme = inst.optString("scheme").takeUnless { it.isEmpty() } ?: "http"
            result.add(
                DiscoveredEditor(
                    id = id,
                    name = name,
                    baseUrl = "$scheme://$host:$port$path",
                ),
            )
        }
        return result
    }
}
