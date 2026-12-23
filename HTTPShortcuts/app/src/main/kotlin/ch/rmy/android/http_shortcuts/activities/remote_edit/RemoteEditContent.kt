package ch.rmy.android.http_shortcuts.activities.remote_edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import ch.rmy.android.http_shortcuts.R
import ch.rmy.android.http_shortcuts.components.FontSize
import ch.rmy.android.http_shortcuts.components.Spacing

@Composable
fun RemoteEditContent(
    viewState: RemoteEditViewState,
    onPasswordChanged: (String) -> Unit,
    onDeviceIdChanged: (String) -> Unit,
    onServerUrlChanged: (String) -> Unit,
    onUploadButtonClicked: () -> Unit,
    onDownloadButtonClicked: () -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(Spacing.MEDIUM)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Spacing.SMALL),
    ) {
        DeviceId(viewState.deviceId, onDeviceIdChanged)
        Password(viewState.password, onPasswordChanged)
        ServerUrl(viewState.serverUrl, onServerUrlChanged)
        DiscoveryStatus(viewState.discoveryState)
        Hint()
        UploadButton(
            enabled = viewState.canUpload,
            onClick = onUploadButtonClicked,
        )
        DownloadButton(
            enabled = viewState.canDownload,
            onClick = onDownloadButtonClicked,
        )
    }
}

@Composable
private fun DeviceId(deviceId: String, onValueChange: (String) -> Unit) {
    TextField(
        modifier = Modifier.fillMaxWidth(),
        label = {
            Text(stringResource(R.string.label_remote_edit_device_id))
        },
        value = deviceId,
        onValueChange = onValueChange,
        supportingText = {
            Text(stringResource(R.string.label_remote_edit_device_id_hint))
        },
        textStyle = TextStyle(
            fontSize = FontSize.HUGE,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Start,
        ),
        singleLine = true,
    )
}

@Composable
private fun Password(password: String, onPasswordChanged: (String) -> Unit) {
    TextField(
        modifier = Modifier.fillMaxWidth(),
        label = {
            Text(stringResource(R.string.label_remote_edit_password))
        },
        value = password,
        onValueChange = onPasswordChanged,
        textStyle = TextStyle(
            fontSize = FontSize.HUGE,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Start,
        ),
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
    )
}

@Composable
private fun ServerUrl(serverUrl: String, onValueChange: (String) -> Unit) {
    TextField(
        modifier = Modifier.fillMaxWidth(),
        label = {
            Text(stringResource(R.string.label_remote_edit_server_url))
        },
        value = serverUrl,
        onValueChange = onValueChange,
        textStyle = TextStyle(
            fontSize = FontSize.HUGE,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Start,
        ),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
    )
}

@Composable
private fun DiscoveryStatus(discoveryState: DiscoveryState) {
    val text: String? = when (discoveryState) {
        DiscoveryState.Idle -> null
        DiscoveryState.Discovering -> stringResource(R.string.remote_edit_discovering)
        is DiscoveryState.Success -> stringResource(R.string.remote_edit_discovered, discoveryState.instanceName)
        DiscoveryState.Failed -> stringResource(R.string.remote_edit_discovery_failed)
    }
    if (text != null) {
        Text(
            text = text,
            fontSize = 12.sp,
            textAlign = TextAlign.Start,
        )
    }
}

@Composable
private fun Hint() {
    Text(
        text = stringResource(R.string.remote_edit_hint),
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun UploadButton(enabled: Boolean, onClick: () -> Unit) {
    ActionButton(
        onClick = onClick,
        enabled = enabled,
        text = stringResource(R.string.button_remote_edit_upload),
    )
}

@Composable
private fun ActionButton(enabled: Boolean, text: String, onClick: () -> Unit) {
    Button(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        enabled = enabled,
    ) {
        Text(text)
    }
}

@Composable
private fun DownloadButton(enabled: Boolean, onClick: () -> Unit) {
    ActionButton(
        onClick = onClick,
        enabled = enabled,
        text = stringResource(R.string.button_remote_edit_download),
    )
}
