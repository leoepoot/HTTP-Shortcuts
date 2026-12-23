package ch.rmy.android.http_shortcuts.activities.remote_edit

import androidx.compose.runtime.Stable

@Stable
data class RemoteEditViewState(
    val dialogState: RemoteEditDialogState? = null,
    val deviceId: String,
    val password: String,
    val serverUrl: String,
    val discoveryState: DiscoveryState = DiscoveryState.Idle,
    val discoveredInstances: List<DiscoveredEditor> = emptyList(),
) {
    val canUpload
        get() = deviceId.isNotEmpty() && password.isNotEmpty() && serverUrl.isNotEmpty()

    val canDownload
        get() = deviceId.isNotEmpty() && password.isNotEmpty() && serverUrl.isNotEmpty()
}

@Stable
sealed class DiscoveryState {
    object Idle : DiscoveryState()
    object Discovering : DiscoveryState()
    data class Success(val instanceName: String) : DiscoveryState()
    object Failed : DiscoveryState()
}
